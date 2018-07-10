package no.nav.ezbrev.pdf.service;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.consumer.HentDokumentConsumer;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Dokumentmal;
import no.nav.ezbrev.domain.to.Sammenlign;
import no.nav.ezbrev.domain.to.SammenlignReply;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.pdf.to.Diff;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.MaskRepository;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import javax.inject.Inject;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
@Slf4j
@Component
public class SammenlignService {

	@Inject
	private PdfService pdfService;

	@Inject
    private HentDokumentConsumer hentDokumentConsumer;

	@Inject
    private BrevdataRepository brevdataRepository;

    @Inject
    private MaskRepository maskRepository;

	public SammenlignReply sammenlign(byte[] dokument,
									  Sammenlign request) throws EzbrevTechnicalException, IOException {

        List<byte[]> godkjent = hentDokumentConsumer.getPng(Long.parseLong(request.getBrevdataId()));
        List<byte[]> ny = pdfService.pdfToPng(dokument);

		byte[] godkjentPdf = hentDokumentConsumer.getPdf(Long.parseLong(request.getBrevdataId()));

        if(godkjent == null || godkjentPdf == null){
            throw new EzbrevTechnicalException(request.getBrevdataId());
        }

        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(Long.parseLong(request.getBrevdataId()));

		Diff diff = pdfService.comparePngs(godkjent, ny,
                maskRepository.findAllByDokumentmal(brevdata.getDokumentmal()))
				.merge(pdfService.comparePdfText(godkjentPdf, dokument));

		int pngSize = 0;
		for(int i = 0; i<diff.getPngDiffs().size(); i++){
            pngSize += pageSize(diff.getPngDiffs().get(i));
        }

        log.info(diff.getPngErrorCount().toString());

		return SammenlignReply.builder()
                .ny(ny)
                .godkjent(godkjent)
                .sider(diff.getPngDiffs())
                .unifiedDiff(diff.getUnifiedDiff())
                .errors(diff.getPngErrorCount())
                .textErrorCount(diff.getTextErrorCount())
                .percentage(100-diff.getPngErrorCount()*100.0/pngSize)
                .build();

        //sp.setGodkjentMalversjon(dv.getGodkjentMalversjon());
        // set the rest of the parameters
		/*

        return SammenlignReply.Builder.with()
                .godkjentMalversjon(dokumentvariant.getGodkjentMalversjon())
                .sider(diff.getPngDiffs())
                .errors(diff.getPngErrorCount())
                .unifiedDiff(diff.getUnifiedDiff())
                .textErrorCount(diff.getTextErrorCount())
                .godkjentMiljoe(dokumentvariant.getGodkjentMiljoe())
                .godkjentAv(dokumentvariant.getGodkjentAv())
                .godkjentDato(ToUtils.format(dokumentvariant.getGodkjentDato()))
                .build();
		 */
	}

    public SammenlignReply sammenlignPercentage(byte[] dokument,
                                                Sammenlign request) throws EzbrevTechnicalException, IOException {

        List<byte[]> godkjent = hentDokumentConsumer.getPng(Long.parseLong(request.getBrevdataId()));
        List<byte[]> ny = pdfService.pdfToPng(dokument);

        if(godkjent == null){
            throw new EzbrevTechnicalException(request.getBrevdataId());
        }

        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(Long.parseLong(request.getBrevdataId()));

        Diff diff = pdfService.comparePngs(godkjent, ny,
                maskRepository.findAllByDokumentmal(brevdata.getDokumentmal()));

        int pngSize = 0;
        for(int i = 0; i<diff.getPngDiffs().size(); i++){
            pngSize += pageSize(diff.getPngDiffs().get(i));
        }

        return SammenlignReply.builder()
                .percentage(100-diff.getPngErrorCount()*100.0/pngSize)
                .build();

        //sp.setGodkjentMalversjon(dv.getGodkjentMalversjon());
        // set the rest of the parameters
		/*

        return SammenlignReply.Builder.with()
                .godkjentMalversjon(dokumentvariant.getGodkjentMalversjon())
                .sider(diff.getPngDiffs())
                .errors(diff.getPngErrorCount())
                .unifiedDiff(diff.getUnifiedDiff())
                .textErrorCount(diff.getTextErrorCount())
                .godkjentMiljoe(dokumentvariant.getGodkjentMiljoe())
                .godkjentAv(dokumentvariant.getGodkjentAv())
                .godkjentDato(ToUtils.format(dokumentvariant.getGodkjentDato()))
                .build();
		 */
    }

    private int pageSize(byte[] page) throws IOException {
        BufferedImage imagePage = ImageIO.read(new ByteArrayInputStream(page));
        int width = imagePage.getWidth();
        int height = imagePage.getHeight();
        return width*height;
    }
}
