package no.nav.ezbrev.pdf.textdiff;


import com.google.common.base.Splitter;
import com.google.common.io.CharStreams;
import difflib.DiffUtils;
import difflib.Patch;
import no.nav.ezbrev.pdf.PdfConstants;
import no.nav.ezbrev.pdf.to.Diff;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.pdfbox.lucene.LucenePDFDocument;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.Reader;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Extract text from PDF and compare texts
 *
 * @author Andreas Berg Skomedal, Visma Consulting.
 */
@Component
public class TextComparer {


	public static final Pattern SEPARATOR_PATTERN = Pattern.compile("\\r?\\n");

	public String extract(byte[] bytes) {
		try {
			Document document = LucenePDFDocument.getDocument(new ByteArrayInputStream(bytes));

            Field contents = document.getField("contents");
			Reader reader = contents.readerValue();
			return CharStreams.toString(reader);
		} catch (IOException e) {
			throw new RuntimeException(e);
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

	public Diff diff(byte[] original, byte[] compareTo) {
		return diff(extract(original), extract(compareTo));
	}

	private List<String> unifiedDiff(List<String> originalList, Patch<String> patch) {
		return DiffUtils.generateUnifiedDiff("referanse", "ny", originalList, patch, PdfConstants.CONTEXT_SIZE);
	}

	private List<String> split(String text) {
		return Splitter.on(SEPARATOR_PATTERN).splitToList(text);
	}
}
