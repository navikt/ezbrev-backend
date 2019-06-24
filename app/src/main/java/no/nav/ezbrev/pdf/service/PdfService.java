package no.nav.ezbrev.pdf.service;

import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.domain.objects.Mask;
import no.nav.ezbrev.exception.EzbrevFunctionalIoException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.pdf.converter.GhostScript;
import no.nav.ezbrev.pdf.pngdiff.ImageMagick;
import no.nav.ezbrev.pdf.textdiff.TextComparer;
import no.nav.ezbrev.pdf.to.Diff;
import no.nav.ezbrev.util.ShellUtils;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toList;


/**
 * @author Andreas Skomedal, Visma Consulting.
 */
@Slf4j
@Component
public class PdfService {

	private static final String PNG = "png";

	private final ImageMagick imageMagick;
	private final GhostScript ghostScript;
	private final TextComparer textComparer;
	private final PdfUtilService pdfUtilService;
	private final ShellUtils shell;


	public PdfService(ImageMagick imageMagick, GhostScript ghostScript, TextComparer textComparer, PdfUtilService pdfUtilService, ShellUtils shell) {
		this.imageMagick = imageMagick;
		this.ghostScript = ghostScript;
		this.textComparer = textComparer;
		this.pdfUtilService = pdfUtilService;
		this.shell = shell;
	}


	public byte[] konverterPdfDokumentToImage(byte[] pdfDokumentInput) throws IOException {
		PDDocument originalDocument = pdDocument(pdfDokumentInput);
		PDFRenderer pdfRenderer = new PDFRenderer(originalDocument);
		PDDocument kovertertDokument = new PDDocument();

		for (int sideTall = 0; sideTall < originalDocument.getNumberOfPages(); sideTall++) {

			Double renderScale = 4D;
			Double sideScale = 1 / renderScale;
			BufferedImage bufferedImage = pdfRenderer.renderImageWithDPI(sideTall, renderScale.floatValue());
			PDImageXObject pdImageXObject = LosslessFactory.createFromImage(originalDocument, bufferedImage);
			Double heightScaled = pdImageXObject.getHeight() * sideScale;
			Double widthScaled = pdImageXObject.getWidth() * sideScale;

			PDPage originalPage = originalDocument.getPage(sideTall);
			originalPage.getCOSObject().removeItem(COSName.CONTENTS);
			kovertertDokument.addPage(originalPage);

			try (PDPageContentStream contentStream = new PDPageContentStream(kovertertDokument, originalPage, PDPageContentStream.AppendMode.OVERWRITE, false, false)) {
				contentStream.drawImage(pdImageXObject, originalPage.getMediaBox().getLowerLeftX(), originalPage.getMediaBox().getLowerLeftY(), widthScaled.floatValue(), heightScaled.floatValue());
			}

		}

		ByteArrayOutputStream dokumentByteStream = new ByteArrayOutputStream();
		kovertertDokument.save(dokumentByteStream);
		originalDocument.close();
		kovertertDokument.close();

		return dokumentByteStream.toByteArray();
	}


	public PDDocument pdDocument(byte[] dokumentInput) throws IOException {

		try (PDDocument document = PDDocument.load(dokumentInput)) {
			return document;
		} catch (EzbrevFunctionalIoException e) {
			log.info(String.format("Fant ingen godkjent pdf dokument, feilmelding={}", e.getMessage()));
			throw new EzbrevFunctionalIoException(String.format("Fant ingen godkjent pdf dokument, feilmelding={}", e.getMessage()), e.getHttpStatus());
		}
	}


	public Diff comparePngs(List<byte[]> original, List<byte[]> compareTo, Set<Mask> masks) throws EzbrevTechnicalException {
		try {
			return comparePngs0(mask(original, masks), mask(compareTo, masks));
		} catch (Exception e) {
			log.error("Sammenligning feilet. Dette er sannsynligvis grunnet for mange kall samtidig", e);
			throw new EzbrevTechnicalException("Sammenligning feilet. Prøv å kjøre sammelign på nytt. Hvis ikke det løser seg så kontakt utviklerne.", e);
		}
	}

	public Diff comparePdfText(byte[] original, byte[] compareTo) {
		return textComparer.diff(original, compareTo);
	}

	private Diff comparePngs0(List<byte[]> original, List<byte[]> compareTo) throws IOException {
		log.info("original size={} compareTo size={}", original.size(), compareTo.size());

		if (original.size() < compareTo.size()) {
			padPages(original, compareTo.size());
		} else if (compareTo.size() < original.size()) {
			padPages(compareTo, original.size());
		}

		List<Path> compareToPngs = shell.saveToFiles(compareTo);
		List<Path> originalPngs = shell.saveToFiles(original);

		log.info("originalPngs={}", originalPngs.stream().map(path -> path.toAbsolutePath().toString()).collect(joining(", ")));
		log.info("compareToPngs={}", compareToPngs.stream().map(path -> path.toAbsolutePath().toString()).collect(joining(", ")));
		try {
			Diff pngDiff = imageMagick.compareImages(originalPngs, compareToPngs);
			return pngDiff;
		} finally {
			// cleanup workarea
			shell.delete(originalPngs);
			shell.delete(compareToPngs);
		}

	}

	void padPages(List<byte[]> pages, int size) throws IOException {
		BufferedImage imagePage = ImageIO.read(new ByteArrayInputStream(pages.get(0)));
		int width = imagePage.getWidth();
		int height = imagePage.getHeight();

		byte[] bytes = createWhitePngPage(width, height);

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

	public List<byte[]> mask(List<byte[]> inPages, Collection<Mask> censors) throws IOException {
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

		switch (maskColor) {
			case YELLOW:
				g.setColor(Color.YELLOW);
				break;
			case LYS_BLACK:
				g.setColor(new Color(255, 20, 147, 127));
				break;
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
