package no.nav.ezbrev.pdf.service;

import de.redsix.pdfcompare.PageArea;
import de.redsix.pdfcompare.PdfComparator;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.domain.objects.Dokumentmal;
import no.nav.ezbrev.domain.objects.Mask;
import no.nav.ezbrev.exception.EzbrevFunctionalIoException;
import no.nav.ezbrev.repository.DokumentmalRepository;
import no.nav.ezbrev.repository.MaskRepository;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.tools.imageio.ImageIOUtil;
import org.springframework.stereotype.Component;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


/**
 * @author Tsigab Angosom Gebremedhin, NAV.
 */


@Component
@Slf4j
public class PdfDokumentProdusertService {


	private final MaskRepository maskRepository;
	private final DokumentmalRepository dokumentmalRepository;

	public PdfDokumentProdusertService(MaskRepository maskRepository,
									   DokumentmalRepository dokumentmalRepository) {
		this.maskRepository = maskRepository;
		this.dokumentmalRepository = dokumentmalRepository;
	}


	public List<byte[]> comparePdf(byte[] expectedPdfDokument, byte[] actualPdfDokument) throws IOException {

		ByteArrayOutputStream byteArrayBrevOutPut = new ByteArrayOutputStream();

		try {
			File actulaPdfFile = File.createTempFile("actual", ".pdf", null);
			FileOutputStream fileOutputStreamActual = new FileOutputStream(actulaPdfFile);
			fileOutputStreamActual.write(actualPdfDokument);

			File expectedPdfFile = File.createTempFile("expected", ".pdf", null);
			FileOutputStream fileOutputStreamExpected = new FileOutputStream(expectedPdfFile);
			fileOutputStreamExpected.write(expectedPdfDokument);

			PdfComparator pdfComparator = new PdfComparator(expectedPdfFile.getPath(), actulaPdfFile.getPath());

			pdfComparator.compare().writeTo(byteArrayBrevOutPut);

			return konverterPdfToImage(byteArrayBrevOutPut.toByteArray());

		} catch (EzbrevFunctionalIoException e) {
			log.warn(String.format("Fant ikke aktual dokument  med feilmelding=%s", e.getMessage()));
			throw new EzbrevFunctionalIoException(String.format("Fant ikke dokument med feilmelding=%s", e.getMessage()), e);
		}


	}


	public List<byte[]> konverterPdfToImage(byte[] inputPdf) throws IOException {
		List<byte[]> listImages = new ArrayList<>();
		try (PDDocument pdfDokument = PDDocument.load(inputPdf)) {
			PDFRenderer pdfRenderer = new PDFRenderer(pdfDokument);
			for (int page = 0; page < pdfDokument.getNumberOfPages(); ++page) {
				ByteArrayOutputStream byteArrayBrevOutPut = new ByteArrayOutputStream();
				BufferedImage bufferedImage = pdfRenderer.renderImageWithDPI(page, 300, ImageType.RGB);
				ImageIOUtil.writeImage(bufferedImage, "png", byteArrayBrevOutPut, 300);
				listImages.add(byteArrayBrevOutPut.toByteArray());

			}
			pdfDokument.close();
			return listImages;

		} catch (IOException e) {
			throw new EzbrevFunctionalIoException(String.format("Fant ikke pdf dokument med  feilmelding=%s ", e.getMessage()), e);
		}
	}

	public List<PageArea> maskedPageArea(String dokumenttypeId) {
		List<Long> dokumentmalIdList = dokumentmalRepository.findDokumentmalIdBydokumenttypeId(dokumenttypeId);
		Long dokumentId = dokumentmalIdList.size() == 1 ? dokumentmalIdList.get(0) : dokumentmalRepository
				.findOpprettetDatoBydokumenttypeId(dokumenttypeId);
		Dokumentmal dokumentmal = dokumentmalRepository.findDokumentmalByDokumentmalId(dokumentId);
		List<Mask> masks = new ArrayList<>(maskRepository.findAllByDokumentmal(dokumentmal));

		return masks.stream().map(mask ->
				new PageArea(mask.getSidenr(), mask.getXStart(), mask.getYStart(), mask.getXSlutt(), mask.getYSlutt()))
				.collect(Collectors.toList());
	}
}