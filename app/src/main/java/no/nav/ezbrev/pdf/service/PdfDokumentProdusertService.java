package no.nav.ezbrev.pdf.service;

import com.testautomationguru.utility.PDFUtil;
import de.redsix.pdfcompare.PdfComparator;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.consumer.HentDokumentConsumer;
import no.nav.ezbrev.domain.objects.FilInfo;
import no.nav.ezbrev.domain.to.GodkjentPdf;
import no.nav.ezbrev.domain.to.Sammenlign;
import no.nav.ezbrev.domain.to.SammenlignReply;
import no.nav.ezbrev.exception.EzbrevFunctionalIoException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.repository.FilinfoRepository;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.tools.imageio.ImageIOUtil;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
public class PdfDokumentProdusertService {

	private static final String OUTPUT_DIR = "/tmp/";
	private final HentDokumentConsumer hentDokumentConsumer;
	private final FilinfoRepository filinfoRepository;

	public PdfDokumentProdusertService(HentDokumentConsumer hentDokumentConsumer, FilinfoRepository filinfoRepository) {
		this.hentDokumentConsumer = hentDokumentConsumer;
		this.filinfoRepository = filinfoRepository;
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
			log.info(String.format("Fant ingen godkjent pdf dokument, feilmelding=%s", e.getMessage()));
			throw new EzbrevFunctionalIoException(String.format("Fant ingen godkjent pdf dokument, feilmelding=%s og HttpStatus:%s", e.getMessage()), e.getHttpStatus());
		}
	}


	private byte[] comparePdf(byte[] expectedPdfDokument, byte[] actualPdfDokument) throws IOException {

		ByteArrayOutputStream byteArrayBrevOutPut = new ByteArrayOutputStream();

		try {
			File actulaPdfFile = File.createTempFile("actual", ".pdf", null);
			FileOutputStream fileOutputStreamActual = new FileOutputStream(actulaPdfFile);
			fileOutputStreamActual.write(actualPdfDokument);

			File expectedPdfFile = File.createTempFile("expected", ".pdf", null);
			FileOutputStream fileOutputStreamExpected = new FileOutputStream(expectedPdfFile);
			fileOutputStreamExpected.write(expectedPdfDokument);
			PdfComparator pdfComparatorResult = new PdfComparator("expected.pdf", "actual.pdf");
			pdfComparatorResult.getResult().writeTo(byteArrayBrevOutPut);
			return byteArrayBrevOutPut.toByteArray();

		} catch (EzbrevFunctionalIoException e) {
			log.warn(String.format("Fant ikke aktual dokument  med feilmelding=%s", e.getMessage()));
			throw new EzbrevFunctionalIoException(String.format("Fant ikke dokument med feilmelding=%s", e.getMessage()), e);
		}

	}


	public List<byte[]> konverterPdfToImage(byte[] inputPdf) throws IOException {

		List<byte[]> listImages = new ArrayList<>();
		ByteArrayOutputStream byteArrayBrevOutPut = new ByteArrayOutputStream();
		try (PDDocument pdfDokument = PDDocument.load(inputPdf)) {
			PDFRenderer pdfRenderer = new PDFRenderer(pdfDokument);
			for (int page = 0; page < pdfDokument.getNumberOfPages(); ++page) {
				BufferedImage bufferedImage = pdfRenderer.renderImageWithDPI(page, 300, ImageType.RGB);
				String fileName = String.format("%spage%s.png", OUTPUT_DIR, page);
				ImageIOUtil.writeImage(bufferedImage, fileName, byteArrayBrevOutPut);
				listImages.add(byteArrayBrevOutPut.toByteArray());

			}
			pdfDokument.close();
			return listImages;

		} catch (IOException e) {
			throw new EzbrevFunctionalIoException(String.format("Fant ikke pdf dokument med  feilmelding=%s ",e.getMessage()),e);
		}
	}


	public SammenlignReply getPdfComperableDifference(byte[] dokument, Sammenlign request) throws EzbrevFunctionalIoException, EzbrevTechnicalException {

		GodkjentPdf godkjentPdf = hentDokumentConsumer.getPdf(request.getBrevdataId());
		if (godkjentPdf.equals(null)) {
			throw new EzbrevTechnicalException(String.format("Fant ingen godkjent PDF med journalpostId=%s,dokuemntInfoId=%s og brevdataId=%s",
					request.getJournalpostId(), request.getDokumentInfoId(), request.getBrevdataId()));
		}

		byte[] referenseDokument = hentReferanseDokument(request.getBrevdataId());

		PDFUtil pdfUtil = new PDFUtil();
		pdfUtil.highlightPdfDifference(Color.BLUE);
		return SammenlignReply.builder().build();

	}

	private byte[] hentReferanseDokument(Long brevdataId) throws EzbrevTechnicalException {
		return hentDokumentConsumer.getPdf(brevdataId).getPdf();
	}

}
