package no.nav.ezbrev.controller;

import no.nav.ezbrev.consumer.HentDokumentConsumer;
import no.nav.ezbrev.domain.to.BestillResponse;
import no.nav.ezbrev.domain.to.Sammenlign;
import no.nav.ezbrev.domain.to.SammenlignListe;
import no.nav.ezbrev.domain.to.SammenlignReply;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.pdf.SammenlignService;
import no.nav.ezbrev.pdf.ShellUtils;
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