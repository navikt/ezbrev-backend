package no.nav.ezbrev.controller;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.consumer.DokprodConsumer;
import no.nav.ezbrev.consumer.FasitConsumer;
import no.nav.ezbrev.domain.to.DokumentTo;
import no.nav.ezbrev.consumer.HentDokumentConsumer;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.to.Bestill;
import no.nav.ezbrev.domain.to.BestillResponse;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.pdf.ShellUtils;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.security.internal.User;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;

import javax.inject.Inject;

@RestController
@RequestMapping("rest")
@Slf4j
@CrossOrigin(origins = "http://localhost:3000")
public class BestillController {

    @Inject
    private HentDokumentConsumer hentDokumentConsumer;

    @Inject
    private BrevdataRepository brevdataRepository;

    @Inject
    private DokprodConsumer dokprodConsumer;

    @GetMapping(value = "/logintest")
    public @ResponseBody
    String loginTest() {
        User.assertAdmin();
        log.info(String.valueOf(User.getUser().getRoles()));
        return null;
    }

    @GetMapping(value = "/brev/{env}/{journalpostId}/{dokumentId}")
    public BestillResponse getBrev(@PathVariable("env") String env,
                              @PathVariable("journalpostId") String journalpostId,
                              @PathVariable("dokumentId") String dokumentId)
            throws EzbrevTechnicalException, EzbrevFunctionalException {
        return hentDokumentConsumer.getDokument(journalpostId,dokumentId,env);
    }

    @GetMapping(value = "/dokprodtest")
    public @ResponseBody
    BestillResponse getDokprodV3() throws Exception {
        Bestill b = Bestill.builder()
                .xml(brevdataRepository.findById((long) 71).get().getXmlInnhold())
                .brevmal("000029")
                .rediger(false)
                .brevmalIsRedigerbar(false)
                .build();
        return dokprodConsumer.bestill("t5", b);
    }

    @GetMapping(value = "/dokprodtestredigerbar")
    public @ResponseBody
    BestillResponse getTestRedigerbar() throws Exception {
        Bestill b = Bestill.builder()
                .xml(brevdataRepository.findById((long) 4).get().getXmlInnhold())
                .brevmal("000064")
                .rediger(true)
                .brevmalIsRedigerbar(true)
                .build();
        return dokprodConsumer.bestill("t5",b);
    }

    @PostMapping(value = "/bestill/{env}")
    public @ResponseBody
    BestillResponse bestill(@PathVariable("env") String env, @RequestBody Bestill bestill)
            throws EzbrevTechnicalException, EzbrevFunctionalException {
        Assert.hasText(bestill.getBrevmal(), "mangler brevmal");
        Assert.hasText(bestill.getXml(), "mangler xml");
        return dokprodConsumer.bestill(env, bestill);
    }

    @PostMapping(value = "/bestill/{env}/{brevmal}/{brevdataId}")
    public BestillResponse bestillBrevdata(@PathVariable("env") String env,
                                           @PathVariable("brevmal") String brevmal,
                                           @PathVariable("brevdataId") Long brevdataId,
                                           @RequestParam(name = "rediger", required = false, defaultValue = "false") Boolean rediger)
            throws EzbrevFunctionalException, EzbrevTechnicalException {
        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
        Bestill bestill = Bestill.builder()
                .brevmalIsRedigerbar(false)
                .rediger(rediger)
                .brevmal(brevmal)
                .xml(brevdata.getXmlInnhold())
                .build();
        return bestill(env, bestill);
    }
}