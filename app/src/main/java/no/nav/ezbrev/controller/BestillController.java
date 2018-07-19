package no.nav.ezbrev.controller;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.consumer.dokprod.DokprodConsumer;
import no.nav.ezbrev.consumer.HentDokumentConsumer;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Mask;
import no.nav.ezbrev.domain.to.Bestill;
import no.nav.ezbrev.domain.to.BestillResponse;
import no.nav.ezbrev.domain.to.JpDokId;
import no.nav.ezbrev.exception.EzbrevAssert;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.pdf.service.PdfService;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.MaskRepository;
import no.nav.ezbrev.security.internal.User;
import no.nav.ezbrev.util.ShellUtils;
import org.springframework.http.MediaType;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;

import javax.inject.Inject;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static java.util.stream.Collectors.toSet;

@RestController
@RequestMapping("rest")
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "https://ezbrev-frontend-t4.nais.preprod.local", "http://127.0.0.1:3000"}, allowCredentials = "true")
public class BestillController {

    @Inject
    private HentDokumentConsumer hentDokumentConsumer;

    @Inject
    private BrevdataRepository brevdataRepository;

    @Inject
    private DokprodConsumer dokprodConsumer;

    @Inject
    private PdfService pdfService;

    @Inject
    private ShellUtils shellUtils;

    @Inject
    private MaskRepository maskRepository;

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
                .xml(brevdataRepository.findById((long) 9446).get().getXmlInnhold())
                .brevmal("000044")
                .rediger(false)
                .build();
        return dokprodConsumer.bestill("q1", b);
    }

    @GetMapping(value = "/dokprodtestredigerbar")
    public @ResponseBody
    BestillResponse getTestRedigerbar() throws Exception {
        Bestill b = Bestill.builder()
                .xml(brevdataRepository.findById((long) 4).get().getXmlInnhold())
                .brevmal("000064")
                .rediger(false)
                .build();
        return dokprodConsumer.bestill("q4",b);
    }

    @PostMapping(value = "/bestill/{env}")
    public @ResponseBody
    BestillResponse bestill(@PathVariable("env") String env, @RequestBody Bestill bestill)
            throws EzbrevTechnicalException, EzbrevFunctionalException {
        EzbrevAssert.hasText(bestill.getBrevmal(),"mangler brevmal");
        EzbrevAssert.hasText(bestill.getXml(),"mangler xml");
        return dokprodConsumer.bestill(env, bestill);
    }

    @PostMapping(value = "/bestillutendokument/{env}/{brevdataId}")
    public @ResponseBody
    JpDokId bestillUtenDokument(@PathVariable("env") String env,
                                @PathVariable("brevdataId") Long brevdataId,
                                @RequestBody Bestill bestill)
            throws EzbrevTechnicalException, EzbrevFunctionalException {
        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
        EzbrevAssert.notNullFunc(brevdata, "Fant ikke brevdata med gitt id.");
        bestill.setXml(brevdata.getXmlInnhold());
        return dokprodConsumer.produserBrev(bestill,env);
    }

    @PostMapping(value = "/bestill/{env}/{brevdataId}")
    public BestillResponse bestillBrevdata(@PathVariable("env") String env,
                                           @PathVariable("brevdataId") Long brevdataId,
                                           @RequestBody Bestill bestill)
            throws EzbrevFunctionalException, EzbrevTechnicalException {
        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
        bestill.setXml(brevdata.getXmlInnhold());
        return bestill(env, bestill);
    }

    @GetMapping(value = "/bestill/pngpages/{env}/{brevdataId}")
    public List<byte[]> pngPages(@PathVariable("env") String env, @PathVariable("brevdataId") Long brevdataId)
            throws EzbrevTechnicalException, EzbrevFunctionalException{
        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
        EzbrevAssert.notNullFunc(brevdata, "Fant ikke brevdata med brevdata = "  + brevdataId);
        Bestill bestill = Bestill.builder()
                .xml(brevdata.getXmlInnhold())
                .brevmal(brevdata.getDokumentmal().getDokumenttypeId().replaceAll("\\D+", ""))
                .rediger(false)
                .build();
        BestillResponse bestillResponse = bestill(env, bestill);
        return pdfService.pdfToPng(bestillResponse.getDocument());
    }

//  @GetMapping(value = "/bestill/masked/{brevdataId}/{page}", produces = MediaType.IMAGE_PNG_VALUE)
    @GetMapping(value = "/bestill/masked/{brevdataId}/{page}")
    public byte[] maskedPage(@PathVariable("brevdataId") Long brevdataId, @PathVariable("page") Integer page)
            throws IOException, EzbrevFunctionalException {
        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
        EzbrevAssert.notNullFunc(brevdata, "Fant ikke brevdata med brevdata = "  + brevdataId);
        Set<Mask> masks = maskRepository.findAllByDokumentmal(brevdata.getDokumentmal()).stream().filter(m -> Objects.equals(m.getSidenr(), page)).collect(toSet());
        byte[] fil = hentDokumentConsumer.getPng(brevdataId).get(page);
        return pdfService.maskPage(fil, masks);
    }
}