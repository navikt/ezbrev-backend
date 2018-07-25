package no.nav.ezbrev.controller;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.consumer.HentDokumentConsumer;
import no.nav.ezbrev.consumer.dokprod.DokprodConsumer;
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
import org.springframework.web.bind.annotation.*;

import javax.inject.Inject;
import java.io.IOException;
import java.util.*;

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

    @GetMapping(value = "/brev/{env}/{journalpostId}/{dokumentId}")
    public BestillResponse getBrev(@PathVariable("env") String env,
                                   @PathVariable("journalpostId") String journalpostId,
                                   @PathVariable("dokumentId") String dokumentId)
            throws EzbrevTechnicalException, EzbrevFunctionalException {
        return hentDokumentConsumer.getDokument(journalpostId,dokumentId,env);
    }

    @ApiOperation(value = "Bestill", notes = "Dette kallet tar inn en bestilling for et brev som skal produseres og gjør kall mot Dokprod for å " +
            "produsere brevet. Brevet som blir produsert blir deretter returnert.")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "OK"),
            @ApiResponse(code = 400, message = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene."),
            @ApiResponse(code = 500, message = "Teknisk feil")
    })
    @PostMapping(value = "/bestill/{env}")
    public @ResponseBody
    BestillResponse bestill(@PathVariable("env") String env,
                            @RequestBody Bestill bestill)
            throws EzbrevTechnicalException, EzbrevFunctionalException {
        EzbrevAssert.hasText(bestill.getBrevmal(),"mangler brevmal");
        EzbrevAssert.hasText(bestill.getXml(),"mangler xml");
        return dokprodConsumer.bestill(env, bestill);
    }

    @ApiOperation(value = "Bestill", notes = "Dette kallet tar inn en bestilling for et brev som skal produseres og gjør kall mot Dokprod for å " +
            "produsere brevet. Brevdata med gitt id hentes fra databasen. Kun journalpostId og dokumentInfoId returneres.")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "OK"),
            @ApiResponse(code = 400, message = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene."),
            @ApiResponse(code = 500, message = "Teknisk feil")
    })
    @PostMapping(value = "/bestillutendokument/{env}/{brevdataId}")
    public @ResponseBody
    JpDokId bestillUtenDokument(@PathVariable("env") String env,
                                @PathVariable("brevdataId") Long brevdataId,
                                @RequestBody Bestill bestill)
            throws EzbrevTechnicalException, EzbrevFunctionalException {
        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
        EzbrevAssert.notNull(brevdata, "Fant ikke brevdata med gitt id.");
        bestill.setXml(brevdata.getXmlInnhold());
        return dokprodConsumer.produserBrev(bestill,env);
    }

    @ApiOperation(value = "Bestill", notes = "Dette kallet tar inn en bestilling for et brev som skal produseres og gjør kall mot Dokprod for å " +
            "produsere brevet. Brevdata med gitt id hentes fra databasen. Brevet som blir produsert blir deretter returnert.")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "OK"),
            @ApiResponse(code = 400, message = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene."),
            @ApiResponse(code = 500, message = "Teknisk feil")
    })
    @PostMapping(value = "/bestill/{env}/{brevdataId}")
    public BestillResponse bestillBrevdata(@PathVariable("env") String env,
                                           @PathVariable("brevdataId") Long brevdataId,
                                           @RequestBody Bestill bestill)
            throws EzbrevFunctionalException, EzbrevTechnicalException {
        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
        EzbrevAssert.hasText(bestill.getBrevmal(), "Mangler brevmal.");
        EzbrevAssert.notNull(brevdata,"Fant ikke brevdata med gitt id.");
        bestill.setXml(brevdata.getXmlInnhold());
        return bestill(env, bestill);
    }

    @ApiOperation(value = "Hent png", notes = "Dette kallet tar inn brevdataiden for å finne tilhørende png-sider med maskering.")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "OK"),
            @ApiResponse(code = 400, message = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene."),
            @ApiResponse(code = 500, message = "Teknisk feil")
    })
    @GetMapping(value = "/bestill/pngpages/{env}/{brevdataId}")
    public List<byte[]> pngMaskedPages(@PathVariable("env") String env,
                                       @PathVariable("brevdataId") Long brevdataId)
            throws EzbrevTechnicalException, EzbrevFunctionalException, IOException {
        List<byte[]> pngList = pngPages(env, brevdataId);
        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
        EzbrevAssert.notNull(brevdata, "Fant ikke brevdata med brevdata = "  + brevdataId);
        Set<Mask> masks = maskRepository.findAllByDokumentmal(brevdata.getDokumentmal());
        List<byte[]> finalList = new ArrayList<>();
        for(int i = 0; i < pngList.size(); i++){
            Set<Mask> tempSet = new HashSet<>();
            for(Mask mask : masks){
                if (mask.getSidenr() == i){
                    tempSet.add(mask);
                }
            }
            finalList.add(pdfService.maskPageOpacity(pngList.get(i), tempSet));
        }
        return finalList;
    }

    public List<byte[]> pngPages(String env, Long brevdataId)
            throws EzbrevTechnicalException, EzbrevFunctionalException{
        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
        EzbrevAssert.notNull(brevdata, "Fant ikke brevdata med brevdata = "  + brevdataId);
        Bestill bestill = Bestill.builder()
                .xml(brevdata.getXmlInnhold())
                .brevmal(brevdata.getDokumentmal().getDokumenttypeId().replaceAll("\\D+", ""))
                .rediger(false)
                .build();
        BestillResponse bestillResponse = bestill(env, bestill);
        return pdfService.pdfToPng(bestillResponse.getDocument());
    }

    @ApiOperation(value = "Hent masker", notes = "Dette kallet tar inn brevdataiden og sidenummeret for å finne tilhørende maskerte side.")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "OK"),
            @ApiResponse(code = 400, message = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene."),
            @ApiResponse(code = 500, message = "Teknisk feil")
    })
    @GetMapping(value = "/bestill/masked/{brevdataId}/{page}/{env}")
    public byte[] maskedPage(@PathVariable("brevdataId") Long brevdataId,
                             @PathVariable("page") Integer page,
                             @PathVariable("env") String env)
            throws IOException, EzbrevFunctionalException, EzbrevTechnicalException {
        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
        EzbrevAssert.notNull(brevdata, "Fant ikke brevdata med brevdata = "  + brevdataId);
        Set<Mask> masks = maskRepository.findAllByDokumentmal(brevdata.getDokumentmal()).stream().filter(m -> Objects.equals(m.getSidenr(), page)).collect(toSet());
        byte[] fil = pngPages(env, brevdataId).get(page);
        return pdfService.maskPageOpacity(fil, masks);
    }

//  @GetMapping(value = "/bestill/masked/{brevdataId}/{page}", produces = MediaType.IMAGE_PNG_VALUE)
//    @GetMapping(value = "/bestill/masked/{brevdataId}/{page}/{env}")
//    public byte[] maskedPage(@PathVariable("brevdataId") Long brevdataId, @PathVariable("page") Integer page, @PathVariable("env") String env)
//            throws IOException, EzbrevFunctionalException {
//        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
//        EzbrevAssert.notNull(brevdata, "Fant ikke brevdata med brevdata = "  + brevdataId);
//        Set<Mask> masks = maskRepository.findAllByDokumentmal(brevdata.getDokumentmal()).stream().filter(m -> Objects.equals(m.getSidenr(), page)).collect(toSet());
//        byte[] fil = hentDokumentConsumer.getPng(brevdataId).get(page);
//        shellUtils.saveToFile(pdfService.maskPageOpacity(fil, masks));
//        return pdfService.maskPageOpacity(fil, masks);
//    }
}