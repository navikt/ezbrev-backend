package no.nav.ezbrev.pdf;


/**
 * @author Andreas Berg Skomedal, Visma Consulting.
 */
public class ImageMagickErrorCallback implements ErrorCallback {

	private int actualErrorCount;

	@Override
	public void error(String errormsg, int exitCode) {
		try {
			// Metrics from imagemagick is sendt to STDERR
			actualErrorCount = Integer.parseInt(errormsg.trim());
		} catch (NumberFormatException e) {
			throw new RuntimeException(String.format("ImageMagick Error(%d): %s", exitCode, errormsg));
		}
	}

	public int getImageMagickErrorCount() {
		return actualErrorCount;
	}
}

