package no.nav.ezbrev.pdf.service;

import de.redsix.pdfcompare.CompareResult;
import de.redsix.pdfcompare.PdfComparator;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.exception.EzbrevFunctionalIoException;
import no.nav.ezbrev.repository.MaskRepository;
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


	public PdfDokumentProdusertService(MaskRepository maskRepository) {
		this.maskRepository = maskRepository;
	}

	private MaskRepository maskRepository;

	public List<byte[]> comparePdf(byte[] expectedPdfDokument, byte[] actualPdfDokument) throws IOException {

		ByteArrayOutputStream byteArrayBrevOutPut = new ByteArrayOutputStream();

		try {
			File actulaPdfFile = File.createTempFile("actual", ".pdf", null);
			FileOutputStream fileOutputStreamActual = new FileOutputStream(actulaPdfFile);
			fileOutputStreamActual.write(actualPdfDokument);

			File expectedPdfFile = File.createTempFile("expected", ".pdf", null);
			FileOutputStream fileOutputStreamExpected = new FileOutputStream(expectedPdfFile);
			fileOutputStreamExpected.write(expectedPdfDokument);

			CompareResult pdfComparatorResult = new PdfComparator(expectedPdfFile.getPath(), actulaPdfFile.getPath())
					.withIgnore("ignore.conf")
					.compare();

			pdfComparatorResult.writeTo(byteArrayBrevOutPut);

			return 	konverterPdfToImage(byteArrayBrevOutPut.toByteArray());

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

	/*public DiffImage compareImage(byte[] originalImage, byte[] expectedImage) throws  IOException{
		BufferedImage bufferedOriginalImage = ImageIO.read(new ByteArrayInputStream(originalImage));
		BufferedImage bufferedExprctedImage = ImageIO.read(new ByteArrayInputStream(expectedImage));
		ImageWithDimension actualImageWithDimension= new ImageWithDimension(bufferedOriginalImage,
				bufferedOriginalImage.getHeight(),bufferedOriginalImage.getWidth());

		ImageWithDimension expectedImageWithDimension = new ImageWithDimension(bufferedExprctedImage,
				bufferedExprctedImage.getHeight(),bufferedExprctedImage.getWidth());

		return null;

	}*/

	public List<byte[]> konverterPdfToImage(byte[] inputPdf) throws IOException {
		List<byte[]> listImages = new ArrayList<>();
		try (PDDocument pdfDokument = PDDocument.load(inputPdf)){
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

	/*public PageArea maskedPageArea(Long maskId){

		Optional<Mask> mask = maskRepository.findMaskByMaskId(maskId);
		PageArea pageArea= new PageArea(0);

		if(mask.isPresent()){
			pageArea= new PageArea(mask.get().getSidenr(),mask.get().getXStart(),mask.get().getYStart(), mask.get().getXSlutt(), mask.get().getYSlutt() );
		}

		return pageArea;
	}*/
}