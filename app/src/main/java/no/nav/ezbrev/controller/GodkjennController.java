package no.nav.ezbrev.controller;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.exception.EzbrevAssert;
import no.nav.ezbrev.security.internal.User;
import no.nav.ezbrev.service.GodkjennService;
import no.nav.ezbrev.consumer.HentDokumentConsumer;
import no.nav.ezbrev.domain.Constants;
import no.nav.ezbrev.domain.kode.FiltypeKode;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Dokumentvariant;
import no.nav.ezbrev.domain.objects.FilInfo;
import no.nav.ezbrev.domain.to.BestillResponse;
import no.nav.ezbrev.domain.to.Godkjenn;
import no.nav.ezbrev.domain.to.GodkjennResponse;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.pdf.service.PdfService;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.DokumentVariantRepository;
import no.nav.ezbrev.repository.FilinfoRepository;
import org.slf4j.MDC;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("rest")
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "https://ezbrev-frontend-t4.nais.preprod.local", "http://127.0.0.1:3000"}, allowCredentials = "true")
public class GodkjennController {

    @Inject
    HentDokumentConsumer hentDokumentConsumer;

    @Inject
    GodkjennService godkjennService;

    @Inject
    PdfService pdfService;

    @Inject
    DokumentVariantRepository dokumentVariantRepository;

    @Inject
    BrevdataRepository brevdataRepository;

    @Inject
    FilinfoRepository filinfoRepository;

    @ApiOperation(value = "Godkjenn", notes = "Dette kallet tar inn et godkjenn-objekt og returnerer en respons med en melding om" +
            "resultatet av godkjenningen.")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "OK"),
            @ApiResponse(code = 400, message = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene."),
            @ApiResponse(code = 500, message = "Teknisk feil")
    })
    @PostMapping(value = "/brevdata/godkjenn")
    public @ResponseBody
    GodkjennResponse godkjenn(@RequestBody Godkjenn godkjenn) throws EzbrevFunctionalException, EzbrevTechnicalException {
        MDC.put(Constants.USER_ID, User.getUser().getUsername() + " - " + User.getUser().getDisplayName());

        assertGodkjenHasNecessaryAttributes(godkjenn);

        BestillResponse response = hentDokumentConsumer.getDokument(godkjenn.getJournalpostId(),
                godkjenn.getDokumentInfoId(), godkjenn.getEnv());
        List<byte[]> pages = pdfService.pdfToPng(response.getDocument());
        godkjenn.setPngPages(pages);
        godkjenn.setPdf(response.getDocument());

        godkjennService.godkjennBrevdata(godkjenn);

        return GodkjennResponse.builder().message("Brevdata godkjent").build();
    }

    @ApiOperation(value = "Hent godkjent", notes = "Dette kallet tar inn brevdataiden for å finne tilhørende godkjente pdf.")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "OK"),
            @ApiResponse(code = 400, message = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene."),
            @ApiResponse(code = 500, message = "Teknisk feil")
    })
    @GetMapping(value = "/brevdata/hentLastGodkjent/{brevdataId}")
    public BestillResponse hentLastGodkjent(@PathVariable(value = "brevdataId") Long brevdataId) throws EzbrevFunctionalException {
        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
        EzbrevAssert.notNull(brevdata, "Finner ikke brevdata med ID " + brevdataId.toString());

        Dokumentvariant dokumentvariant = dokumentVariantRepository.findDokumentvariantByBrevdata(brevdata);
        EzbrevAssert.notNull(dokumentvariant, "Finner ingen dokumentvariant for denne brevdataen");
        List<FilInfo> filInfos = filinfoRepository.findAllByDokumentvariant(dokumentvariant);
        EzbrevAssert.notEmpty(filInfos, "Ingen godkjente filer funnet for dokumentvarianten.");

        ArrayList<byte[]> files = new ArrayList<>();
        for (FilInfo filInfo : filInfos) {
            if (filInfo.getFiltypeKode() == FiltypeKode.PDF)
                files.add(filInfo.getFil());
        }
        return BestillResponse.builder()
                .document(files.get(0))
                .build();
    }

    private void assertGodkjenHasNecessaryAttributes(@RequestBody Godkjenn godkjenn) {
        Assert.notNull(godkjenn.getBrevdataId(), "Kan ikke godkjenne brevdata. Mangler brevdataId");
        Assert.hasText(godkjenn.getEnv(), "Kan ikke godkjenne brevdata. Mangler miljø");
        Assert.hasText(godkjenn.getBeskrivelse(), "Kan ikke godkjenne brevdata. Mangler beskrivelse");
        Assert.hasText(godkjenn.getJournalpostId(), "Kan ikke godkjenne brevdata. Mangler journalpostId");
        Assert.hasText(godkjenn.getDokumentInfoId(), "Kan ikke godkjenne brevdata. Mangler dokumentInfoId");
    }
}
