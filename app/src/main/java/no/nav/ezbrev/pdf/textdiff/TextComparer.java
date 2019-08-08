package no.nav.ezbrev.pdf.textdiff;


import com.google.common.base.Splitter;
import difflib.DiffUtils;
import difflib.Patch;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.pdf.to.Diff;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.PDFTextStripperByArea;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Extract text from PDF and compare texts
 *
 * @author Andreas Berg Skomedal, Visma Consulting.
 * Tsigab Angosom Gebremedhin, NAV.
 */
@Component
public class TextComparer {

	public static final int CONTEXT_SIZE = 3;
	private static final Pattern SEPARATOR_PATTERN = Pattern.compile("\\r?\\n");

	private String extract(byte[] bytes) throws EzbrevFunctionalException {
		try (PDDocument pdDocument = PDDocument.load(bytes)) {

			PDFTextStripperByArea stripper = new PDFTextStripperByArea();
			stripper.setSortByPosition(true);
			PDFTextStripper textStripper = new PDFTextStripper();
			return textStripper.getText(pdDocument);

		} catch (IOException e) {
			throw new EzbrevFunctionalException(e.getMessage());
		}
	}

	public Diff diff(String original, String compareTo) {
		List<String> originalList = split(original);
		List<String> compareToList = split(compareTo);

		Patch<String> diff = DiffUtils.diff(originalList, compareToList);
		List<String> unifiedDiff = unifiedDiff(originalList, diff);

		return Diff.builder().textErrorCount(diff.getDeltas().size())
				.unifiedDiff(unifiedDiff)
				.build();
	}

	public Diff diff(byte[] original, byte[] compareTo) throws EzbrevFunctionalException {
		return diff(extract(original), extract(compareTo));
	}

	private List<String> unifiedDiff(List<String> originalList, Patch<String> patch) {
		return DiffUtils.generateUnifiedDiff("referanse", "ny", originalList, patch, CONTEXT_SIZE);
	}

	private List<String> split(String text) {
		return Splitter.on(SEPARATOR_PATTERN).splitToList(text);
	}
}
