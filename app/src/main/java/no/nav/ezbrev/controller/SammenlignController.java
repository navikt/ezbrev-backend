package no.nav.ezbrev.controller;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.consumer.dokprod.DokprodConsumer;
import no.nav.ezbrev.consumer.HentDokumentConsumer;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.to.*;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.pdf.service.SammenlignService;
import no.nav.ezbrev.util.ShellUtils;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.DokumentVariantRepository;
import org.springframework.dao.NonTransientDataAccessException;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.inject.Inject;
import javax.validation.Valid;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
@RequestMapping(value = "/rest", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
@CrossOrigin(origins = "http://localhost:3000")
public class SammenlignController {

    static final String FALSE = "false";

    @Inject
    private HentDokumentConsumer hentDokumentConsumer;

    @Inject
    private SammenlignService sammenlignService;

    @Inject
    private ShellUtils shell;

    @Inject
    private DokumentVariantRepository dokumentVariantRepository;

    @Inject
    private BrevdataRepository brevdataRepository;

    @Inject
    private DokprodConsumer dokprodConsumer;


    @PostMapping(value = "/sammenlign")
    public SammenlignReply sammenlign(@Valid @RequestBody Sammenlign sammenlign)
            throws EzbrevFunctionalException, EzbrevTechnicalException, IOException {
        String journalpostId = sammenlign.getJournalpostId();
        String dokumentInfoId = sammenlign.getDokumentInfoId();
        String env = sammenlign.getEnv();

        BestillResponse response = hentDokumentConsumer.getDokument(journalpostId,dokumentInfoId,env);

        SammenlignReply sp = sammenlignService.sammenlign(response.getDocument(), sammenlign);

        return sp;
    }

    @PostMapping(value = "/sammenlignliste")
    public List<SammenlignReply> sammenlignliste(@Valid @RequestBody SammenlignListe sammenlignListe)
            throws EzbrevFunctionalException, EzbrevTechnicalException, IOException {
        List<SammenlignReply> splist = new ArrayList<>();
        for (int i = 0; i<sammenlignListe.getSammenlignList().size(); i++){
            splist.add(sammenlign(sammenlignListe.getSammenlignList().get(i)));
        }
        return splist;
    }

    @PostMapping(value = "/sammenligndataliste/{env}")
    public List<RegtestTo> sammenlignDataliste(@PathVariable("env") String env,
                                                     @Valid @RequestBody SammenlignListe list) {
        List<RegtestTo> regtestTos = new ArrayList<>();
        for (int i = 0; i<list.getDataList().length; i++){
            Long brevdataId = list.getDataList()[i];
            String brevmal = dokumentVariantRepository.findDokumentvariantByBrevdata(brevdataRepository
                    .findBrevdataByBrevdataId(brevdataId)).getDokumentmal().getDokumenttypeId();
            try {
                Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
                Bestill bestill = Bestill.builder().xml(brevdata.getXmlInnhold())
                        .brevmal(brevmal)
                        .rediger(false)
                        .build();
                BestillResponse response = dokprodConsumer.bestill(env, bestill);
                Sammenlign sammenlign = Sammenlign.builder().brevdataId(brevdataId.toString())
                        .dokumentInfoId(response.getDokumentInfoId())
                        .journalpostId(response.getJournalpostId())
                        .env(env)
                        .build();
                SammenlignReply sp = sammenlignService.sammenlignPercentage(response.getDocument(), sammenlign);
                regtestTos.add(RegtestTo.builder()
                        .brevdataId(brevdataId)
                        .brevmal(bestill.getBrevmal())
                        .percentage(sp.getPercentage())
                        .build());
            } catch (Exception e){
                regtestTos.add(RegtestTo.builder()
                        .brevdataId(brevdataId)
                        .brevmal(null)
                        .percentage(0)
                        .build());
            }
        }
        return regtestTos;
    }

    @PostMapping(value = "/sammenlignprosent/{env}")
    public RegtestTo sammenlignPercentage(@PathVariable("env") String env,
                                               @Valid @RequestBody SammenlignPercentage request) throws IOException, EzbrevTechnicalException, EzbrevFunctionalException {
        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(request.getBrevdataId());

        Bestill bestill = Bestill.builder().xml(brevdata.getXmlInnhold())
                .brevmal(request.getBrevmal())
                .rediger(false)
                .build();
        BestillResponse response = dokprodConsumer.bestill(env, bestill);
        Sammenlign sammenlign = Sammenlign.builder().brevdataId(request.getBrevdataId().toString())
                .dokumentInfoId(response.getDokumentInfoId())
                .journalpostId(response.getJournalpostId())
                .env(env)
                .build();
        try {
            SammenlignReply sp = sammenlignService.sammenlignPercentage(response.getDocument(), sammenlign);
            return RegtestTo.builder()
                    .brevdataId(request.getBrevdataId())
                    .brevmal(bestill.getBrevmal())
                    .percentage(sp.getPercentage())
                    .build();
        } catch (EzbrevTechnicalException e){
            return RegtestTo.builder()
                    .brevdataId(request.getBrevdataId())
                    .brevmal(null)
                    .percentage(0)
                    .build();
        }
    }

    JpDokId bestillUtenDokument(String env, Bestill bestill) throws EzbrevFunctionalException, EzbrevTechnicalException {
        return dokprodConsumer.produserBrev(bestill,env);
    }

/*
    @RequestMapping(value = "/{env}/{brevdataId}", method = RequestMethod.POST)
    public SammenlignReply sammenlignByBrevdata(@PathVariable("env") String env,
                                                @PathVariable("brevdataId") Long brevdataId,
                                                @RequestParam(value = "light", defaultValue = FALSE, required = false) boolean light)
            throws PdfComparisonException {
        BestillResponse bestillResponse = bestillController.bestillBrevdata(env, brevdataId, false);
        SammenlignReply reply = brevtestService.sammenlignBestilling(bestillResponse, brevdataId);
        if (light) {
            reply.clearBlobs();
        }
        return reply;
    }
*/
}