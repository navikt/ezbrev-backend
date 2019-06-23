package no.nav.ezbrev.pdf.service;

import de.redsix.pdfcompare.CompareResult;
import de.redsix.pdfcompare.PdfComparator;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.consumer.HentDokumentConsumer;
import no.nav.ezbrev.consumer.dokprod.DokprodConsumer;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.to.Bestill;
import no.nav.ezbrev.domain.to.BestillResponse;
import no.nav.ezbrev.domain.to.GodkjentPdf;
import no.nav.ezbrev.domain.to.Sammenlign;
import no.nav.ezbrev.domain.to.SammenlignReply;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.pdf.to.Diff;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.FilinfoRepository;
import no.nav.ezbrev.repository.MaskRepository;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentInformation;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import javax.inject.Inject;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
public class SammenlignService {


	private final PdfService pdfService;
	private final HentDokumentConsumer hentDokumentConsumer;
	private final BrevdataRepository brevdataRepository;
	private final MaskRepository maskRepository;
	private final FilinfoRepository filinfoRepository;
	private final DokprodConsumer dokprodConsumer;

	public SammenlignService(PdfService pdfService, HentDokumentConsumer hentDokumentConsumer, BrevdataRepository brevdataRepository, MaskRepository maskRepository, FilinfoRepository filinfoRepository, DokprodConsumer dokprodConsumer) {
		this.pdfService = pdfService;
		this.hentDokumentConsumer = hentDokumentConsumer;
		this.brevdataRepository = brevdataRepository;
		this.maskRepository = maskRepository;
		this.filinfoRepository = filinfoRepository;
		this.dokprodConsumer = dokprodConsumer;
	}

	public byte[] hentReferanseDokument(Long brevdataId) throws EzbrevTechnicalException, IOException, EzbrevFunctionalException {
//		Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
		return hentDokumentConsumer.getPdf(brevdataId).getPdf();
	}


	/*public CompareResult pdfSammenlignResult(byte[] originalDokumant, byte[] expectedDokument){
		try(PDDocument original=PDDocument.load(originalDokumant); PDDocument forventDokument = PDDocument.load(expectedDokument)) {
			PDDocumentInformation pdDocumentInformation = new PDDocumentInformation();
			pdDocumentInformation.getTitle()
			return new PdfComparator(original,forventDokument).compare();

		} catch (IOException e){
			throw new EzbrevTechnicalException(String.format("Feilet med producksjon av EZBREV dokument med feil={}",e))
		}


	}*/

	public SammenlignReply sammenlign(byte[] dokument,Sammenlign request) throws EzbrevTechnicalException, IOException, EzbrevFunctionalException {

		PDDocument pdDokument= PDDocument.load(dokument);

		GodkjentPdf godkjentPdf = hentDokumentConsumer.getPdf(request.getBrevdataId());
//
		if(godkjentPdf == null){
			throw new EzbrevTechnicalException(String.format("Fant ingen godkjent PDF med journalpostId=%s, dokumentInfoId=%s, brevmal=%s og brevdataId=%s i Joark databasen", request.getJournalpostId(), request.getDokumentInfoId(), request.getBrevmal(), request.getBrevdataId().toString()));
		}
//
//        List<byte[]> godkjent = pdfService.pdfToPng(godkjentPdf.getPdf());

		byte[] referanseDokument = hentReferanseDokument(request.getBrevdataId());
		List<byte[]> referanse = pdfService.pdfToPng(referanseDokument);
		List<byte[]> ny = pdfService.pdfToPng(dokument);

		if (referanse == null) {
			throw new EzbrevTechnicalException(String.format("Fant ingen godkjent PNG for brevmal=%s og brevdataId=%s", request.getBrevmal(), request.getBrevdataId().toString()));
		}

		Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(request.getBrevdataId());

		log.info(String.format("Number of pages: %s", referanse.size()));

		Diff diff = pdfService.comparePngs(referanse, ny,
				maskRepository.findAllByDokumentmal(brevdata.getDokumentmal()))
				.merge(pdfService.comparePdfText(referanseDokument, dokument));

		return SammenlignReply.builder()
				.sider(diff.getPngDiffs())
				.unifiedDiff(diff.getUnifiedDiff())
				.errors(diff.getPngErrorCount())
				.textErrorCount(diff.getTextErrorCount())
				.godkjentAv(godkjentPdf.getGodkjentAv())
				.godkjentDato(godkjentPdf.getGodkjentDato())
				.build();
	}

	public SammenlignReply sammenlignPercentage(byte[] dokument, Sammenlign request) throws EzbrevTechnicalException, IOException, EzbrevFunctionalException {

//        List<byte[]> godkjent = hentDokumentConsumer.getPng(request.getBrevdataId());

		byte[] brevdataReferanse = hentReferanseDokument(request.getBrevdataId());
		List<byte[]> ny = pdfService.pdfToPng(dokument);
		List<byte[]> referanse = pdfService.pdfToPng(brevdataReferanse);


//        if(godkjent == null){
//			throw new EzbrevTechnicalException(String.format("Fant ingen godkjent PNG for brevmal=%s og brevdataId=%s", request.getBrevmal(), request.getBrevdataId().toString()));
//        }

		Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(request.getBrevdataId());

		Diff diff = pdfService.comparePngs(referanse, ny,
				maskRepository.findAllByDokumentmal(brevdata.getDokumentmal()));

		int pngSize = 0;
		for (int i = 0; i < diff.getPngDiffs().size(); i++) {
			pngSize += pageSize(diff.getPngDiffs().get(i));
		}

		return SammenlignReply.builder()
				.percentage(100 - diff.getPngErrorCount() * 100.0 / pngSize)
				.build();
	}

	private int pageSize(byte[] page) throws IOException {
		BufferedImage imagePage = ImageIO.read(new ByteArrayInputStream(page));
		int width = imagePage.getWidth();
		int height = imagePage.getHeight();
		return width * height;
	}
}
