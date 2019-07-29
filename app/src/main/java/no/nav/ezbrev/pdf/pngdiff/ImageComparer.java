package no.nav.ezbrev.pdf.pngdiff;


import com.github.romankh3.image.comparison.ImageComparison;
import com.github.romankh3.image.comparison.ImageComparisonUtil;
import com.github.romankh3.image.comparison.model.ComparisonState;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.pdf.to.Diff;
import org.apache.pdfbox.tools.imageio.ImageIOUtil;
import org.springframework.stereotype.Component;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;


/**
 * @author Tsigab Angosom Gebremedhin, NAV.
 */


@Component
@Slf4j
public class ImageComparer {

	private static final String PNG = "png";

	public Diff hentImageDiff(List<Path> aktualPngs, List<Path> compareToPngs) throws IOException {

		Integer errorCount = 0;
		List<byte[]> pngDiff = new ArrayList<>();
		for (int i = 0; i < aktualPngs.size(); i++) {
			Path aktualPngPath = aktualPngs.get(i);
			Path expectedPng = compareToPngs.get(i);
			ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
			BufferedImage aktualImage = ImageComparisonUtil.readImageFromFile(aktualPngPath.toFile());
			BufferedImage comparedTo = ImageComparisonUtil.readImageFromFile(expectedPng.toFile());
			BufferedImage compareResult = new ImageComparison(comparedTo, aktualImage).compareImages().getResult();
			ComparisonState comparisonState = new ImageComparison(comparedTo, aktualImage).compareImages().getComparisonState();
			ImageIOUtil.writeImage(compareResult, PNG, byteArrayOutputStream);
			if (comparisonState == ComparisonState.MISMATCH || comparisonState == ComparisonState.SIZE_MISMATCH) {
				errorCount += 1;
			}

			pngDiff.add(byteArrayOutputStream.toByteArray());

		}
		return Diff.builder()
				.pngDiffs(pngDiff)
				.pngErrorCount(errorCount)
				.build();
	}
}
