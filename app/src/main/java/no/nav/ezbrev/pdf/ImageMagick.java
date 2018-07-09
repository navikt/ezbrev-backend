package no.nav.ezbrev.pdf;

import com.google.common.collect.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import javax.imageio.ImageIO;
import javax.inject.Inject;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Wrapper for ImageMagick
 *
 * @author Andreas Berg Skomedal, Visma Consulting.
 */
@Component
public class ImageMagick {

	private static Logger logger = LoggerFactory.getLogger(ImageMagick.class);

	private ShellUtils shell;
	private ImageMagickErrorCallback errorCallback = new ImageMagickErrorCallback();

	public static final String BIN = "compare";
	public static final String DIFF_PREFIX = "diff-";

	/**
	 * Compare two png files
	 *
	 * @param originalPngs  PNG files of document one
	 * @param compareToPngs PNG files of document two
	 * @return Diff containing diffFile and errorCount
	 */
	public Diff compareImages(List<Path> originalPngs, List<Path> compareToPngs) {
		Assert.notNull(originalPngs, "original null");
		Assert.notNull(compareToPngs, "compareToPngs null");
		Assert.isTrue(originalPngs.size() == compareToPngs.size(),
				String.format("PDFs do not have the same amount of pages, <%d> vs <%d>",
						originalPngs.size(), compareToPngs.size()));

		logger.debug("Comparing {} pages.", originalPngs.size());

		int errorCount = 0;
		List<byte[]> pngDiffs = Lists.newArrayList();
		for (int i = 0; i < originalPngs.size(); i++) {
			Path original = originalPngs.get(i);
			Path compareTo = compareToPngs.get(i);
			Path diff = compareTo.resolveSibling(DIFF_PREFIX + compareTo.getFileName());

			shell.checkRead(original, compareTo);
			shell.delete(diff);
			shell.checkWrite(diff);

			// -metric AE corresponds to absolute number of pixel errors
			String command = String.format(BIN + " -metric AE -compose difference %s %s %s",
					original.toAbsolutePath().toString(),
					compareTo.toAbsolutePath().toString(),
					diff.toAbsolutePath().toString());

			shell.runcommand(command, errorCallback);

			shell.checkExists(diff);
			try {
				pngDiffs.add(Files.readAllBytes(diff));
			} catch (IOException e) {
				throw new RuntimeException(e);
			} finally {
				shell.delete(diff);
			}
			errorCount += errorCallback.getImageMagickErrorCount();
		}
		return Diff.builder()
				.pngDiffs(pngDiffs)
				.pngErrorCount(errorCount)
				.build();
	}



	/**
	 * Convenience overload for {@link #compareImages(List, List)}
	 *
	 * @param original  original PNG
	 * @param compareTo compareTo PNG
	 * @return Diff containing diffFile and errorCount
	 */
	public Diff compareImages(Path original, Path compareTo) {
		ArrayList<Path> originalAsList = Lists.newArrayList();
		ArrayList<Path> compareToAsList = Lists.newArrayList();
		originalAsList.add(original);
		compareToAsList.add(compareTo);
		return compareImages(originalAsList, compareToAsList);
	}

	@Inject
	public void setShell(ShellUtils shell) {
		this.shell = shell;
	}

}
