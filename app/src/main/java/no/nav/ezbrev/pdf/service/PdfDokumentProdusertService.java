package no.nav.ezbrev.pdf.service;

import com.google.common.io.Files;
import de.redsix.pdfcompare.CompareResult;
import de.redsix.pdfcompare.PdfComparator;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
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


/**
 * @author Tsigab Angosom Gebremedhin, NAV.
 */


@Component
@Slf4j
public class PdfDokumentProdusertService {


	public ComparePdfResult comparePdf(byte[] expectedPdfDokument, byte[] actualPdfDokument) throws Exception {


		try {
			File actulaPdfFile = File.createTempFile("actual", ".pdf", null);
			FileOutputStream fileOutputStreamActual = new FileOutputStream(actulaPdfFile);
			fileOutputStreamActual.write(actualPdfDokument);
			File expectedPdfFile = File.createTempFile("expected", ".pdf", null);
			FileOutputStream fileOutputStreamExpected = new FileOutputStream(expectedPdfFile);
			fileOutputStreamExpected.write(expectedPdfDokument);
			PdfComparator comparator = new PdfComparator(expectedPdfFile.getPath(), actulaPdfFile.getPath())
					.withIgnore("ingnore.conf");
			CompareResult compareResult = comparator.compare();

			try {
				compareResult.writeTo("temp");
				List<byte[]> pngBilder = konverterPdfToImage(Files.toByteArray(new File("temp.pdf")));

				return ComparePdfResult.builder()
						.pngDiffImages(pngBilder)
						.pdfErrorCount(compareResult.getDifferences().size())
						.build();
			} finally {

				new File("temp.pdf").delete();
				fileOutputStreamActual.close();
				fileOutputStreamExpected.close();
			}

		} catch (EzbrevFunctionalException e) {
			log.warn(String.format("Fant ikke aktual dokument  med feilmelding=%s", e.getMessage()));
			throw new EzbrevFunctionalException(String.format("Fant ikke dokument med feilmelding=%s", e.getMessage()), e);
		}

	}

	public List<byte[]> konverterPdfToImage(byte[] inputPdf) throws EzbrevFunctionalException {
		List<byte[]> listImages = new ArrayList<>();
		try (PDDocument pdfDokument = PDDocument.load(inputPdf)) {
			PDFRenderer pdfRenderer = new PDFRenderer(pdfDokument);
			for (int page = 0; page < pdfDokument.getNumberOfPages(); ++page) {
				ByteArrayOutputStream byteArrayBrevOutPut = new ByteArrayOutputStream();
				BufferedImage bufferedImage = pdfRenderer.renderImageWithDPI(page, 200, ImageType.RGB);
				ImageIOUtil.writeImage(bufferedImage, "png", byteArrayBrevOutPut, 200);
				listImages.add(byteArrayBrevOutPut.toByteArray());

			}
			return listImages;

		} catch (IOException e) {
			throw new EzbrevFunctionalException(String.format("Fant ikke pdf dokument med  feilmelding=%s ", e.getMessage()), e);
		}
	}


}