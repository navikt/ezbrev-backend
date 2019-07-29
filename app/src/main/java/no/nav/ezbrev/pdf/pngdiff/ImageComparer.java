package no.nav.ezbrev.pdf.pngdiff;


import com.github.romankh3.image.comparison.ImageComparison;
import com.github.romankh3.image.comparison.model.ComparisonResult;
import com.github.romankh3.image.comparison.model.ComparisonState;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.pdf.to.Diff;
import org.apache.pdfbox.tools.imageio.ImageIOUtil;
import org.springframework.stereotype.Component;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


/**
 * @author Tsigab Angosom Gebremedhin, NAV.
 */


@Component
@Slf4j
public class ImageComparer {

	private static final String PNG = "png";

	public Diff hentImageDiff(List<BufferedImage> aktualPngs, List<BufferedImage> compareToPngs) throws IOException {

		Integer errorCount = 0;
		List<byte[]> pngDiff = new ArrayList<>();
		for (int i = 0; i < aktualPngs.size(); i++) {
			ByteArrayOutputStream byteArrayOutputStream= new ByteArrayOutputStream();
			ComparisonResult compareResult = new ImageComparison(compareToPngs.get(i), aktualPngs.get(i)).compareImages();

			BufferedImage bufferedImageDiff = compareResult.getResult();
			ComparisonState comparisonState = compareResult.getComparisonState();
			ImageIOUtil.writeImage(bufferedImageDiff, PNG, byteArrayOutputStream);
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
