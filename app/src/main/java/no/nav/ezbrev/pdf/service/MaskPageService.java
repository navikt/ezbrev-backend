package no.nav.ezbrev.pdf.service;

import com.google.common.collect.Lists;
import no.nav.ezbrev.domain.objects.Mask;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Collection;
import java.util.List;

import static java.util.stream.Collectors.toList;

@Component
public class MaskPageService {


	private static final String PNG = "png";

	public List<byte[]> mask(List<byte[]> inPages, Collection<Mask> censors) throws Exception {
		List<byte[]> processedPages = Lists.newArrayList();
		for (int i = 0; i < inPages.size(); i++) {
			final int finalI = i;
			List<Mask> pageCensors = censors.stream().filter(cs -> cs.getSidenr() == (finalI)).collect(toList());
			byte[] page = inPages.get(i);
			if (!pageCensors.isEmpty()) {
				byte[] censored = maskPage(page, pageCensors, MaskColor.YELLOW);
				processedPages.add(censored);
			} else {
				processedPages.add(page);
			}
		}
		return processedPages;
	}

	public byte[] maskPage(byte[] page, Collection<Mask> censors, MaskColor maskColor) throws Exception {
		BufferedImage imagePage = ImageIO.read(new ByteArrayInputStream(page));
		Graphics2D g = imagePage.createGraphics();

		if (maskColor == MaskColor.YELLOW) {
			g.setColor(Color.YELLOW);
		} else {
			g.setColor(new Color(255, 20, 147, 127));
		}

		try {
			censors.forEach(section -> g.fillRect(section.getXStart(), section.getYStart(), section.getWidth(), section.getHeight()));
		} finally {
			g.dispose();
		}
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		ImageIO.write(imagePage, PNG, output);
		return output.toByteArray();
	}
}
