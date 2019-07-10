package no.nav.ezbrev.controller;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.consumer.HentDokumentConsumer;
import no.nav.ezbrev.domain.kode.FiltypeKode;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Dokumentvariant;
import no.nav.ezbrev.domain.objects.FilInfo;
import no.nav.ezbrev.domain.to.BestillResponse;
import no.nav.ezbrev.domain.to.Godkjenn;
import no.nav.ezbrev.domain.to.GodkjennResponse;
import no.nav.ezbrev.exception.EzbrevAssert;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevFunctionalIoException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.pdf.service.PdfService;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.DokumentVariantRepository;
import no.nav.ezbrev.repository.FilinfoRepository;
import no.nav.ezbrev.service.GodkjennService;
import org.springframework.http.HttpStatus;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import javax.inject.Inject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("rest")
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "https://ezbrev-frontend-t4.nais.preprod.local", "http://127.0.0.1:3000"}, allowCredentials = "true")
public class GodkjennController {


    private final HentDokumentConsumer hentDokumentConsumer;
    private final GodkjennService godkjennService;
    private final PdfService pdfService;
    private final DokumentVariantRepository dokumentVariantRepository;
    private final BrevdataRepository brevdataRepository;
    private final FilinfoRepository filinfoRepository;

    public GodkjennController(HentDokumentConsumer hentDokumentConsumer, GodkjennService godkjennService, PdfService pdfService, DokumentVariantRepository dokumentVariantRepository, BrevdataRepository brevdataRepository, FilinfoRepository filinfoRepository) {
        this.hentDokumentConsumer = hentDokumentConsumer;
        this.godkjennService = godkjennService;
        this.pdfService = pdfService;
        this.dokumentVariantRepository = dokumentVariantRepository;
        this.brevdataRepository = brevdataRepository;
        this.filinfoRepository = filinfoRepository;
    }

    @ApiOperation(value = "Godkjenn", notes = "Dette kallet tar inn et godkjenn-objekt og returnerer en respons med en melding om" +
            "resultatet av godkjenningen.")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "OK"),
            @ApiResponse(code = 400, message = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene."),
            @ApiResponse(code = 500, message = "Teknisk feil")
    })
    @PostMapping(value = "/brevdata/godkjenn")
    public @ResponseBody GodkjennResponse godkjenn(@RequestBody Godkjenn godkjenn)
            throws IOException, EzbrevTechnicalException, EzbrevFunctionalException {
        assertGodkjenHasNecessaryAttributes(godkjenn);

        BestillResponse response = hentDokumentConsumer.getDokument(godkjenn.getJournalpostId(),
                godkjenn.getDokumentInfoId(), godkjenn.getEnv());
        try {
            List<byte[]> pages = pdfService.pdfToPng(response.getDocument());
            godkjenn.setPngPages(pages);
            godkjenn.setPdf(response.getDocument());
            godkjennService.godkjennBrevdata(godkjenn);
        } catch (EzbrevFunctionalIoException e){
            log.warn(String.format("Kann ikke godkjenn brevdata med feilmelding={}",e));
            throw new EzbrevFunctionalIoException(String.format("Kann ikke godkjenn brevdata med feilmelding=%s",e.getMessage()),
                    HttpStatus.BAD_REQUEST);
        }

        return GodkjennResponse.builder().message("Brevdata godkjent").build();
    }

    @ApiOperation(value = "Hent godkjent", notes = "Dette kallet tar inn brevdataiden for å finne tilhørende godkjente pdf.")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "OK"),
            @ApiResponse(code = 400, message = "Ugyldig input. Denne feilen vil returneres hvis det feil i input verdiene."),
            @ApiResponse(code = 500, message = "Teknisk feil")
    })
    @GetMapping(value = "/brevdata/hentLastGodkjent/{brevdataId}")
    public BestillResponse hentLastGodkjent(@PathVariable(value = "brevdataId") Long brevdataId)
            throws EzbrevFunctionalException {
        Optional<Brevdata> brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
        EzbrevAssert.notNull(brevdata, "Finner ikke brevdata med ID " + brevdataId.toString());

        Dokumentvariant dokumentvariant = brevdata.map(brev->dokumentVariantRepository.findDokumentvariantByBrevdata(brev))
                .orElseThrow(()-> new EzbrevFunctionalException(String.format("Fant ingen dokumentvariant med brevdataId=%s",brevdataId)));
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
