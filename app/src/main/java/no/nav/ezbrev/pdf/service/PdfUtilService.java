package no.nav.ezbrev.pdf.service;

import com.typesafe.config.ConfigException;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.exception.EzbrevFunctionalIoException;
import org.apache.commons.lang3.StringUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import static java.lang.Integer.parseInt;

/**
 * service that exposes PDF operations
 *
 * @author Andreas Skomedal, Visma Consulting.
 */
@Slf4j
@Component
public class PdfUtilService {


	/**
	 * Find pagecunt, try fast method first, fallback on pdfbox
	 *
	 * @param pdf the pdf to count pages
	 * @return number of pages
	 */
	public int getNumberOfPages(byte[] pdf) throws IOException {
		try {
			return getNumberOfPagesManually(pdf);
		} catch (IllegalArgumentException e) {
			log.info("failed to count pages for pdf", e);
			return getNumberOfPagesPdfBox(pdf);
		}
	}


	/**
	 * Use pdfbox to find pagecount, is very slow
	 *
	 * @param pdf the pdf to count pages
	 * @return number of pages
	 */
	private int getNumberOfPagesPdfBox(byte[] pdf) throws IOException {
		try (PDDocument document = PDDocument.load(new ByteArrayInputStream(pdf))) {
			return document.getNumberOfPages();
		} catch (EzbrevFunctionalIoException e) {
			throw new EzbrevFunctionalIoException(String.format("Fant ingen pd brevdata med feilmelding:%s",e.getMessage()),e.getCause());
		}
	}

	/**
	 * Use fast method to find pagecount, is very naive and may fail for many
	 * pdfs that don't follow the PDF specification.
	 *
	 * @param pdf the pdf to count pages
	 * @return number of pages
	 */
	private int getNumberOfPagesManually(byte[] pdf) {
		try {
			return doGetNumberOfPagesManually(pdf);
		} catch (Exception e) {
			throw new IllegalArgumentException("Failed to get pagecount manually", e);
		}
	}

	private int doGetNumberOfPagesManually(byte[] pdf) {
		PdfParser parser = new PdfParser(pdf);
		String trailer = parser.readTrailer();

		String root = findAttr(trailer, "/Root");
		int rootObjId = refToObjId(root);

		parser.seekToObject(rootObjId);
		String catalog = parser.readObject();
		String catalogPagesAttr = findAttr(catalog, "/Pages");
		int pagesObjId = refToObjId(catalogPagesAttr);

		parser.seekToObject(pagesObjId);
		String pages = parser.readObject();
		String countAttr = findAttr(pages, "/Count");

		String countAttrValue = attrOnObject(countAttr, 1);
		return parseInt(countAttrValue);
	}

	private int refToObjId(String object) {
		return parseInt(attrOnObject(object, 1));
	}

	private String attrOnObject(String object, int attrNum) {
		String[] rootSplit = object.split("\\s");
		return rootSplit[attrNum];
	}

	private String findAttr(String object, String attr) {
		int attrStart = StringUtils.indexOf(object, attr);
		int attrEndRaw = StringUtils.indexOf(object.substring(attrStart + 1), '/');
		if (attrEndRaw == -1) {
			attrEndRaw = StringUtils.indexOf(object.substring(attrStart + 1), ">>");
		}
		if (attrEndRaw == -1) {
			attrEndRaw = StringUtils.indexOf(object.substring(attrStart + 1), "endobj");
		}
		int attrEnd = attrStart + 1 + attrEndRaw;
		return object.substring(attrStart, attrEnd);
	}

	/**
	 * Statefull pdf parser
	 */
	static class PdfParser {
		final byte[] pdf;
		final int startxref;
		final int length;

		int pos;

		public PdfParser(byte[] pdf) {
			this.pdf = pdf;
			pos = pdf.length - 1;
			length = pdf.length;

			readUpUntil("%%EOF");
			startxref = parseInt(readLineUp());
			readUpUntil("startxref");
		}

		String readLineUp() {
			trimUp();
			Assert.isTrue(pos > 0, "passed start of file");

			StringBuilder b = new StringBuilder();
			while (pos > 0) {
				char c = (char) pdf[--pos];
				if (eol(c)) {
					trimUp();
					break;
				}
				b.insert(0, c);
			}
			return b.toString();
		}

		String readLineDown() {
			trimDown();
			Assert.isTrue(pos < length - 1, "passed end of file");

			StringBuilder b = new StringBuilder();
			while (pos > 0) {
				char c = (char) pdf[pos++];
				if (eol(c)) {
					trimDown();
					break;
				}
				b.append(c);
			}
			return b.toString();
		}

		void readUpUntil(String s) {
			String line;
			while (!(line = readLineUp()).equals(s)) {
				log.trace("discarding: " + line);
			}
		}

		String readObject() {
			String line = readLineDown();
			StringBuilder b = new StringBuilder(line);
			while (!line.contains("endobj")) {
				line = readLineDown();
				b.append(line);
			}
			return b.toString();
		}

		String readTrailer() {
			String line = readLineUp();
			StringBuilder b = new StringBuilder(line);
			while (!line.startsWith("trailer")) {
				line = readLineUp();
				b.insert(0, line);
			}
			return b.toString();
		}

		void seekToObject(int objectId) {
			// do lookup in xref table
			pos = startxref;
			readLineDown();
			for (int i = 0; i <= objectId; i++) {
				readLineDown();
			}
			String addressLine = readLineDown();
			String[] split = addressLine.split("\\s");
			pos = parseInt(split[0]);
		}

		boolean eol(char c) {
			return c == 10 || c == 13;
		}

		void trimUp() {
			while (pos > 1 && eol((char) pdf[pos - 1])) {
				pos--;
			}
		}

		void trimDown() {
			while (pos < length - 1 && eol((char) pdf[pos + 1])) {
				pos++;
			}
		}

	}

}
