package no.nav.ezbrev.pdf;

import java.util.List;

/**
 * Collection object for a pdf diff
 *
 * @author Andreas Berg Skomedal, Visma Consulting.
 */
public class Diff {

	private List<String> unifiedDiff;
	private List<byte[]> pngDiffs;
	/**
	 * At png quality 200, all pixels can be off in a 500+ page document to overflow the int
	 */
	private Integer pngErrorCount;
	private Integer textErrorCount;

	public Diff withTextErrorCount(Integer textErrorCount) {
		this.textErrorCount = textErrorCount;
		return this;
	}

	public Diff withUnifiedDiff(List<String> unifiedDiff) {
		this.unifiedDiff = unifiedDiff;
		return this;
	}

	public Diff withPngErrorCount(Integer pngErrorCount) {
		this.pngErrorCount = pngErrorCount;
		return this;
	}

	public Diff withPngDiffs(List<byte[]> pngDiff) {
		this.pngDiffs = pngDiff;
		return this;
	}

	/**
	 * Merge non-null fields from other diff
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

	public Integer getTextErrorCount() {
		return textErrorCount;
	}

	public List<String> getUnifiedDiff() {
		return unifiedDiff;
	}

	public Integer getPngErrorCount() {
		return pngErrorCount;
	}

	public List<byte[]> getPngDiffs() {
		return pngDiffs;
	}
}
