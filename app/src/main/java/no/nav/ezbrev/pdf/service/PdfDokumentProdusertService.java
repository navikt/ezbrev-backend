package no.nav.ezbrev.pdf.service;

import com.testautomationguru.utility.CompareMode;
import com.testautomationguru.utility.PDFUtil;
import de.redsix.pdfcompare.CompareResult;
import de.redsix.pdfcompare.ImageWithDimension;
import de.redsix.pdfcompare.PageArea;
import de.redsix.pdfcompare.PageDiffCalculator;
import de.redsix.pdfcompare.PdfComparator;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.domain.objects.Mask;
import no.nav.ezbrev.domain.to.SammenlignReply;
import no.nav.ezbrev.exception.EzbrevFunctionalIoException;
import no.nav.ezbrev.repository.FilinfoRepository;
import no.nav.ezbrev.repository.MaskRepository;
import org.apache.commons.io.IOUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.tools.PDFToImage;
import org.apache.pdfbox.tools.imageio.ImageIOUtil;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import javax.swing.text.html.Option;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Component
@Slf4j
public class PdfDokumentProdusertService {

	private static final String OUTPUT_DIR = "/tmp/";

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



	public List<byte[]> konverterPdfToImage(byte[] inputPdf) throws IOException {
		List<byte[]> listImages = new ArrayList<>();
		try (PDDocument pdfDokument = PDDocument.load(inputPdf)) {
			PDFRenderer pdfRenderer = new PDFRenderer(pdfDokument);
			for (int page = 0; page < pdfDokument.getNumberOfPages(); ++page) {
				ByteArrayOutputStream byteArrayBrevOutPut = new ByteArrayOutputStream();
				BufferedImage bufferedImage = pdfRenderer.renderImageWithDPI(page, 300, ImageType.RGB);
				String imagefilNavn = String.format("page%s.png", page);
				ImageIOUtil.writeImage(bufferedImage, "png", byteArrayBrevOutPut, 300);
				listImages.add(byteArrayBrevOutPut.toByteArray());

			}
			pdfDokument.close();
			return listImages;

		} catch (IOException e) {
			throw new EzbrevFunctionalIoException(String.format("Fant ikke pdf dokument med  feilmelding=%s ", e.getMessage()), e);
		}
	}

	public PageArea maskedPageArea(Long maskId){

		Optional<Mask> mask = maskRepository.findMaskByMaskId(maskId);
		PageArea pageArea= new PageArea(0);

		if(mask.isPresent()){
			pageArea= new PageArea(mask.get().getSidenr(),mask.get().getXStart(),mask.get().getYStart(), mask.get().getXSlutt(), mask.get().getYSlutt() );
		}

		return pageArea;
	}
}