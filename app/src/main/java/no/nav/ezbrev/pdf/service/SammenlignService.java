package no.nav.ezbrev.pdf.service;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.consumer.hentdokument.HentDokumentConsumer;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Mask;
import no.nav.ezbrev.domain.to.GodkjentPdf;
import no.nav.ezbrev.domain.to.Sammenlign;
import no.nav.ezbrev.domain.to.SammenlignReply;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.pdf.textdiff.TextComparer;
import no.nav.ezbrev.pdf.to.Diff;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.MaskRepository;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Set;


@Slf4j
@Component
public class SammenlignService {

	private final PdfService pdfService;
	private final HentDokumentConsumer hentDokumentConsumer;
	private final BrevdataRepository brevdataRepository;
	private final MaskRepository maskRepository;
	private final PdfDokumentProdusertService pdfDokumentProdusertService;
	private final TextComparer textComparer;

	public SammenlignService(PdfService pdfService, HentDokumentConsumer hentDokumentConsumer,
							 BrevdataRepository brevdataRepository, MaskRepository maskRepository,
							 PdfDokumentProdusertService pdfDokumentProdusertService, TextComparer textComparer) {
		this.pdfService = pdfService;
		this.hentDokumentConsumer = hentDokumentConsumer;
		this.brevdataRepository = brevdataRepository;
		this.maskRepository = maskRepository;
		this.pdfDokumentProdusertService = pdfDokumentProdusertService;
		this.textComparer = textComparer;
	}

	private byte[] hentReferanseDokument(Long brevdataId) throws EzbrevTechnicalException, EzbrevFunctionalException {
		return hentDokumentConsumer.getPdf(brevdataId).getPdf();
	}


	public SammenlignReply pdfComparator(byte[] dokument, Sammenlign request) throws EzbrevTechnicalException, EzbrevFunctionalException, IOException {
		GodkjentPdf godkjentPdf = hentDokumentConsumer.getPdf(request.getBrevdataId());
		if (godkjentPdf == null) {
			throw new EzbrevTechnicalException(String.format("Fant ingen godkjent PDF med journalpostId=%s, dokumentInfoId=%s, brevmal=%s og brevdataId=%s i Joark databasen", request.getJournalpostId(),
					request.getDokumentInfoId(), request.getBrevmal(), request.getBrevdataId().toString()));
		}

		byte[] referanseDokument = hentReferanseDokument(request.getBrevdataId());
		if (referanseDokument == null) {
			throw new EzbrevTechnicalException(String.format("Fant ingen godkjent PNG for brevmal=%s og brevdataId=%s", request.getBrevmal(), request.getBrevdataId().toString()));
		}

		Set<Mask> masks = brevdataRepository.findBrevdataByBrevdataId(request.getBrevdataId())
				.map(brevdata -> maskRepository.findAllByDokumentmal(brevdata.getDokumentmal()))
				.orElseThrow(() -> new EzbrevFunctionalException(String.
						format("Fant ikke brev med brevdataId=%s", request.getBrevdataId())));

		List<byte[]> differncePDF = pdfDokumentProdusertService.comparePdf(referanseDokument, dokument);
		Diff textDiff = textComparer.diff(referanseDokument, dokument);
		Diff imageDiff = pdfService.comparePngs(pdfDokumentProdusertService.konverterPdfToImage(referanseDokument),
				pdfDokumentProdusertService.konverterPdfToImage(dokument), masks);

		return SammenlignReply.builder()
				.sider(differncePDF)
				.textErrorCount(textDiff.getTextErrorCount())
				.errors(imageDiff.getPngErrorCount())
				.unifiedDiff(textDiff.getUnifiedDiff())
				.godkjentAv(godkjentPdf.getGodkjentAv())
				.godkjentDato(godkjentPdf.getGodkjentDato())
				.build();
	}


	public SammenlignReply sammenlignPercentage(byte[] dokument, Sammenlign request) throws EzbrevTechnicalException, IOException, EzbrevFunctionalException {

		byte[] brevdataReferanse = hentReferanseDokument(request.getBrevdataId());
		List<byte[]> ny = pdfDokumentProdusertService.konverterPdfToImage(dokument);
		List<byte[]> referanse = pdfDokumentProdusertService.konverterPdfToImage(brevdataReferanse);

		Optional<Brevdata> brevdata = brevdataRepository.findBrevdataByBrevdataId(request.getBrevdataId());


		Diff diff = pdfService.comparePngs(referanse, ny,
				maskRepository.findAllByDokumentmal(brevdata.isPresent() ? brevdata.get().getDokumentmal() : null));

		int pngSize = 0;
		for (int i = 0; i < diff.getPngDiffs().size(); i++) {
			pngSize += pageSize(diff.getPngDiffs().get(i));
		}


		return SammenlignReply.builder()
				.percentage(pngSize != 0 ? 100 - diff.getPngErrorCount() * 100.0 / pngSize : 100)
				.build();
	}

	private int pageSize(byte[] page) throws IOException {
		BufferedImage imagePage = ImageIO.read(new ByteArrayInputStream(page));
		return imagePage.getHeight() * imagePage.getHeight();
	}
}
