package no.nav.ezbrev.pdf.service;

import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.domain.objects.Mask;
import no.nav.ezbrev.exception.EzbrevFunctionalIoException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.pdf.pngdiff.ImageComparer;
import no.nav.ezbrev.pdf.to.Diff;
import no.nav.ezbrev.util.ShellUtils;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import static java.util.stream.Collectors.toList;


/**
 * @author Andreas Skomedal, Visma Consulting.
 */
@Slf4j
@Component
public class PdfService {

	private static final String PNG = "png";

	private final ImageComparer imageComparer;
	private final ShellUtils shell;

	public PdfService(ImageComparer imageComparer, ShellUtils shell) {
		this.imageComparer = imageComparer;
		this.shell = shell;
	}

	public Diff comparePngs(List<byte[]> original, List<byte[]> compareTo, Set<Mask> masks) throws EzbrevTechnicalException {
		try {
			return comparePngs0(mask(original, masks), mask(compareTo, masks));
		} catch (Exception e) {
			log.error("Sammenligning feilet. Dette er sannsynligvis grunnet for mange kall samtidig", e);
			throw new EzbrevTechnicalException("Sammenligning feilet. Prøv å kjøre sammelign på nytt. Hvis ikke det løser seg så kontakt utviklerne.", e);
		}
	}

	public List<BufferedImage> konvertByteToBufferedImage(List<byte[]> byteArrayImage) throws IOException {

		List<BufferedImage> originalBufferedImage = new ArrayList<>();
		for (int i = 0; i < byteArrayImage.size(); i++) {
			ByteArrayInputStream byteArrayInputStreams = new ByteArrayInputStream(byteArrayImage.get(i));
			BufferedImage bufferedImage = ImageIO.read(byteArrayInputStreams);
			originalBufferedImage.add(bufferedImage);
			File tempDir = com.google.common.io.Files.createTempDir();
			File fil = File.createTempFile(String.format("image_%s", i), ".png", tempDir);
			ImageIO.write(originalBufferedImage.get(i), "png", fil);
			//ImageIOUtil.writeImage(originalBufferedImage.get(i),fil.getName(),300);


		}

		return originalBufferedImage;
	}

	private Diff comparePngs0(List<byte[]> original, List<byte[]> compareTo) throws IOException {
		log.info("original size={} compareTo size={}", original.size(), compareTo.size());

		if (original.size() < compareTo.size()) {
			padPages(original, compareTo.size());
		} else if (compareTo.size() < original.size()) {
			padPages(compareTo, original.size());
		}

		List<BufferedImage> compareToPngs = konvertByteToBufferedImage(compareTo);
		List<BufferedImage> originalPngs = konvertByteToBufferedImage(original);

		log.info("originalPngs={}", originalPngs.stream().map(image -> image.getHeight()).collect(toList()));
		log.info("compareToPngs={}", compareToPngs.stream().map(image -> image.getHeight()).collect(toList()));
		try {
			return imageComparer.hentImageDiff(originalPngs, compareToPngs);

		} catch (EzbrevFunctionalIoException e) {
			throw new EzbrevFunctionalIoException(String.format("Fant ikke bilde med bufferimage format"));
		}

	}


	private void padPages(List<byte[]> pages, int size) throws IOException {
		BufferedImage imagePage = ImageIO.read(new ByteArrayInputStream(pages.get(0)));
		byte[] bytes = createWhitePngPage(imagePage.getWidth(), imagePage.getHeight());
		int oldSize = pages.size();
		for (int i = 0; i < size - oldSize; i++) {
			pages.add(Arrays.copyOf(bytes, bytes.length));
		}
	}

	private byte[] createWhitePngPage(int width, int height) throws IOException {
		BufferedImage bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);
		Graphics2D graphics = bufferedImage.createGraphics();
		try {
			graphics.setColor(Color.WHITE);
			graphics.fillRect(0, 0, width, height);
		} finally {
			graphics.dispose();
		}
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		ImageIO.write(bufferedImage, PNG, output);
		return output.toByteArray();
	}

	private List<byte[]> mask(List<byte[]> inPages, Collection<Mask> censors) throws IOException {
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

	public byte[] maskPage(byte[] page, Collection<Mask> censors, MaskColor maskColor) throws IOException {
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
