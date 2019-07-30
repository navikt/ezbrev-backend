package no.nav.ezbrev.pdf.to;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * Collection object for a pdf pngDiffImages
 *
 * @author Andreas Berg Skomedal, Visma Consulting.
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

	/**
	 * Merge non-null fields from other pngDiffImages
	 *
	 * @param other the other Diff
	 * @return this Diff
	 */
	public Diff merge(Diff other) {
		if (other.getTextErrorCount() != null) {
			textErrorCount = other.getTextErrorCount();
		}
		if (other.getUnifiedDiff() != null) {
			unifiedDiff = other.getUnifiedDiff();
		}
		if (other.getPngErrorCount() != null) {
			pngErrorCount = other.getPngErrorCount();
		}
		if (other.getPngDiffs() != null) {
			pngDiffs = other.getPngDiffs();
		}
		return this;
	}

}
