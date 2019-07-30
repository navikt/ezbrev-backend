package no.nav.ezbrev.util;

/**
 * Callback for pdfErrorCount given when executing shell commands.
 *
 * @author Andreas Berg Skomedal, Visma Consulting.
 */
public interface ErrorCallback {

	/**
	 * Callback for pdfErrorCount.
	 * Callback will be called if anything is written to stdErr or if exitCode is not 0
	 *
	 * @param errormsg the errormsg
	 * @param exitCode the exitCode
	 */
	void error(String errormsg, int exitCode);
}
