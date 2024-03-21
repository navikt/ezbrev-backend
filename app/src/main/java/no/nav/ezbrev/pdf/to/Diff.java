package no.nav.ezbrev.pdf.to;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * Collection object for a pdf pngDiffImages
 */
@Builder
@Data
public class Diff {

	private List<String> unifiedDiff;
	private List<byte[]> pngDiffs;
	private int pngSize;
	/**
	 * At png quality 200, all pixels can be off in a 500+ page document to overflow the int
	 */
	private Integer pngErrorCount;
	private Integer textErrorCount;
}