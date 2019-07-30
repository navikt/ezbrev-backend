package no.nav.ezbrev.pdf.service;

import com.google.common.io.Files;
import de.redsix.pdfcompare.CompareResult;
import de.redsix.pdfcompare.CompareResultWithPageOverflow;
import de.redsix.pdfcompare.Exclusions;
import de.redsix.pdfcompare.PageArea;
import de.redsix.pdfcompare.PdfComparator;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.domain.objects.Dokumentmal;
import no.nav.ezbrev.domain.objects.Mask;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevFunctionalIoException;
import no.nav.ezbrev.repository.BrevdataRepository;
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
import java.util.Set;
import java.util.stream.Collectors;


/**
 * @author Tsigab Angosom Gebremedhin, NAV.
 */


@Component
@Slf4j
public class PdfDokumentProdusertService {


	private final MaskRepository maskRepository;
	private final DokumentmalRepository dokumentmalRepository;
	private final BrevdataRepository brevdataRepository;

	public PdfDokumentProdusertService(MaskRepository maskRepository, DokumentmalRepository dokumentmalRepository,
									   BrevdataRepository brevdataRepository) {
		this.maskRepository = maskRepository;
		this.dokumentmalRepository = dokumentmalRepository;
		this.brevdataRepository = brevdataRepository;
	}

	public ComparePdfResult comparePdf(byte[] expectedPdfDokument, byte[] actualPdfDokument, Long brevdataId) throws IOException {


		try {
			File actulaPdfFile = File.createTempFile("actual", ".pdf", null);
			FileOutputStream fileOutputStreamActual = new FileOutputStream(actulaPdfFile);
			fileOutputStreamActual.write(actualPdfDokument);

			File expectedPdfFile = File.createTempFile("expected", ".pdf", null);
			FileOutputStream fileOutputStreamExpected = new FileOutputStream(expectedPdfFile);
			fileOutputStreamExpected.write(expectedPdfDokument);

			PdfComparator comparator = new PdfComparator(expectedPdfFile.getPath(), actulaPdfFile.getPath());
			maskedPageArea(brevdataId).forEach(comparator::with);
			CompareResult compareResult = comparator.compare();

			try {
				compareResult.writeTo("temp");
				return ComparePdfResult.builder()
						.pngDiffImages(konverterPdfToImage(Files.toByteArray(new File("temp.pdf"))))
						.pdfErrorCount(compareResult.getDifferences().size())
						.build();
			} finally {
				new File("temp.pdf").delete();
			}

		} catch (EzbrevFunctionalIoException e) {
			log.warn(String.format("Fant ikke aktual dokument  med feilmelding=%s", e.getMessage()));
			throw new EzbrevFunctionalIoException(String.format("Fant ikke dokument med feilmelding=%s", e.getMessage()), e);
		} catch (EzbrevFunctionalException e) {
			throw new EzbrevFunctionalIoException(String.format("Fant ikke dokument med feilmelding=%s", e.getMessage()), e);
		}


	}


	public List<byte[]> konverterPdfToImage(byte[] inputPdf) throws IOException {
		List<byte[]> listImages = new ArrayList<>();
		try (PDDocument pdfDokument = PDDocument.load(inputPdf)) {
			PDFRenderer pdfRenderer = new PDFRenderer(pdfDokument);
			for (int page = 0; page < pdfDokument.getNumberOfPages(); ++page) {
				ByteArrayOutputStream byteArrayBrevOutPut = new ByteArrayOutputStream();
				BufferedImage bufferedImage = pdfRenderer.renderImageWithDPI(page, 200, ImageType.RGB);
				ImageIOUtil.writeImage(bufferedImage, "png", byteArrayBrevOutPut, 200);
				listImages.add(byteArrayBrevOutPut.toByteArray());

			}
			pdfDokument.close();
			return listImages;

		} catch (IOException e) {
			throw new EzbrevFunctionalIoException(String.format("Fant ikke pdf dokument med  feilmelding=%s ", e.getMessage()), e);
		}
	}

	public List<PageArea> maskedPageArea(Long brevdataId) throws EzbrevFunctionalException{
		Set<Mask> masks = brevdataRepository.findBrevdataByBrevdataId(brevdataId)
				.map(brevdata -> maskRepository.findAllByDokumentmal(brevdata.getDokumentmal()))
				.orElseThrow(() -> new EzbrevFunctionalException(String.
						format("Fant ikke brev med brevdataId=%s", brevdataId)));
		return masks.stream().map(mask ->
				new PageArea(mask.getSidenr()+1, mask.getXStart()+660, mask.getYStart()+270, mask.getXSlutt()+660, mask.getYSlutt()+270))
				.collect(Collectors.toList());
	}
}