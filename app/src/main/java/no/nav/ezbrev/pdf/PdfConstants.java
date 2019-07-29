package no.nav.ezbrev.pdf;

/**
 * Constants used in the PDF tools
 *
 * @author Andreas Berg Skomedal, Visma Consulting.
 */
public final class PdfConstants {

	/**
	 * DPI of PNG used in comparison
	 */
	public static final int QUALITY = 200;

	/**
	 * Context size for unified text-diff
	 */
	public static final int CONTEXT_SIZE = 3;

	public static final String WORK_DIR;

	static {
		String workdir = System.getProperty("folder.workdir");
		if (workdir == null) {
			workdir = System.getProperty("java.io.tmpdir");

		}
		WORK_DIR = workdir;
	}

	private PdfConstants() {
	}


}
