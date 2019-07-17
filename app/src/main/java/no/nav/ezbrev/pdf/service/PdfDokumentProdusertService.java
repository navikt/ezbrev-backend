package no.nav.ezbrev.pdf.service;

import de.redsix.pdfcompare.PdfComparator;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.exception.EzbrevFunctionalIoException;
import no.nav.ezbrev.repository.FilinfoRepository;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.tools.imageio.ImageIOUtil;
import org.springframework.stereotype.Component;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
public class PdfDokumentProdusertService {

	private static final String OUTPUT_DIR = "/tmp/";
	private final FilinfoRepository filinfoRepository;

	public PdfDokumentProdusertService(FilinfoRepository filinfoRepository) {
		this.filinfoRepository = filinfoRepository;
	}


	public byte[] comparePdf(byte[] expectedPdfDokument, byte[] actualPdfDokument) throws IOException {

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


	public byte[] produserByteArrayFraPDFDokument(String filNavn) throws IOException{

		File fil = new File(filNavn);
		ByteArrayOutputStream dokumentByteStream = new ByteArrayOutputStream();
		FileInputStream fileInputStream = new FileInputStream(fil);
		byte[] byteArrayData = new byte[(int)fil.length()];
		fileInputStream.read(byteArrayData);
		fileInputStream.close();
		return byteArrayData;
	}




	public List<byte[]> konverterPdfToImage(byte[] inputPdf) throws IOException {

		List<byte[]> listImages = new ArrayList<>();
		ByteArrayOutputStream byteArrayBrevOutPut = new ByteArrayOutputStream();
		try (PDDocument pdfDokument = PDDocument.load(inputPdf)) {
			PDFRenderer pdfRenderer = new PDFRenderer(pdfDokument);
			for (int page = 0; page < pdfDokument.getNumberOfPages(); ++page) {
				BufferedImage bufferedImage = pdfRenderer.renderImageWithDPI(page, 300, ImageType.RGB);
				String imagefilNavn = String.format("%spage%s.png", OUTPUT_DIR, page);
				ImageIOUtil.writeImage(bufferedImage, imagefilNavn, byteArrayBrevOutPut, 300);
				listImages.add(byteArrayBrevOutPut.toByteArray());

			}
			pdfDokument.close();
			return listImages;

		} catch (IOException e) {
			throw new EzbrevFunctionalIoException(String.format("Fant ikke pdf dokument med  feilmelding=%s ", e.getMessage()), e);
		}
	}
}