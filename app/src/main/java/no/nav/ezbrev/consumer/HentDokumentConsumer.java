package no.nav.ezbrev.consumer;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.config.alias.NavAppCertAlias;
import no.nav.ezbrev.config.alias.ServiceuserAlias;
import no.nav.ezbrev.config.cxf.CxfTimeoutOutInterceptor;
import no.nav.ezbrev.config.cxf.DokumentproduksjonInfoV1Timeouts;
import no.nav.ezbrev.config.cxf.SystemuserPasswordCallback;
import no.nav.ezbrev.config.sts.STSConfig;
import no.nav.ezbrev.domain.kode.FiltypeKode;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Dokumentvariant;
import no.nav.ezbrev.domain.objects.FilInfo;
import no.nav.ezbrev.domain.to.BestillResponse;
import no.nav.ezbrev.domain.to.GodkjentPdf;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.DokumentVariantRepository;
import no.nav.ezbrev.repository.FilinfoRepository;
import no.nav.modig.security.ws.SystemSAMLOutInterceptor;
import no.nav.tjeneste.virksomhet.journal.v2.binding.HentDokumentDokumentIkkeFunnet;
import no.nav.tjeneste.virksomhet.journal.v2.binding.HentDokumentSikkerhetsbegrensning;
import no.nav.tjeneste.virksomhet.journal.v2.binding.JournalV2;
import no.nav.tjeneste.virksomhet.journal.v2.informasjon.Variantformater;
import no.nav.tjeneste.virksomhet.journal.v2.meldinger.HentDokumentRequest;
import no.nav.tjeneste.virksomhet.journal.v2.meldinger.HentDokumentResponse;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.apache.cxf.ws.addressing.WSAddressingFeature;
import org.apache.cxf.ws.security.wss4j.WSS4JOutInterceptor;
import org.apache.wss4j.dom.WSConstants;
import org.apache.wss4j.dom.handler.WSHandlerConstants;
import org.springframework.http.HttpStatus;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import javax.inject.Inject;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Slf4j
@Component
public class HentDokumentConsumer {

    private static final String EXCEPTION_EXPRESSION_STRING = "#{!httpStatus.equals(HttpStatus.NOT_FOUND)}";

    @Inject
    private BrevdataRepository brevdataRepository;

    @Inject
    private DokumentVariantRepository dokumentVariantRepository;

    @Inject
    private FilinfoRepository filinfoRepository;

    @Inject
    private DokumentproduksjonInfoV1Timeouts timeouts;

    @Inject
    private NavAppCertAlias navAppCertAlias;

    @Inject
    private FasitConsumer fasitConsumer;

    @Inject
    private ServiceuserAlias serviceuserAlias;

    @Inject
	private STSConfig stsConfig;

    public HentDokumentConsumer() {

    }

    public BestillResponse getDokument(String journalpostId, String dokumentId, String env) throws EzbrevTechnicalException, EzbrevFunctionalException {
        JournalV2 journalV2 = getjournalV2(env);
        HentDokumentRequest request = new HentDokumentRequest();
        request.setJournalpostId(journalpostId);
        request.setDokumentId(dokumentId);
        Variantformater vf = new Variantformater();
        vf.setValue("ARKIV"); // PRODUKSJON if redigerbart
        request.setVariantformat(vf);
        HentDokumentResponse response;
        try {
            response = journalV2.hentDokument(request);
        } catch (HentDokumentDokumentIkkeFunnet hentDokumentDokumentIkkeFunnet) {
            log.warn("Fant ikke dokumentet", hentDokumentDokumentIkkeFunnet);
            throw new EzbrevFunctionalException(String.format("Fant ikke dokumentet med journalId=%s og dokumentId=%s. Kan skyldes at " +
                    "brevet ikke er godkjent for redigerbare brev",journalpostId,dokumentId),
                    hentDokumentDokumentIkkeFunnet, "Dokument ikke funnet", HttpStatus.BAD_REQUEST);
        } catch (HentDokumentSikkerhetsbegrensning hentDokumentSikkerhetsbegrensning) {
            log.warn("Kunne ikke hente dokumenter", hentDokumentSikkerhetsbegrensning);
            throw new EzbrevFunctionalException(String.format("Kunne ikke hente dokumenter med journalId=%s og dokumentId=%s " +
                    "på grunn av sikkerhetsbegrensning", journalpostId, dokumentId),hentDokumentSikkerhetsbegrensning,
                    "Dokument kan ikke hentes", HttpStatus.FORBIDDEN);
        }
        return BestillResponse.builder()
                .dokumentInfoId(dokumentId)
                .journalpostId(journalpostId)
                .document(response.getDokument())
                .build();
    }

    public JournalV2 getjournalV2(String env) {
        String endpointurl = fasitConsumer.getJoarkJournalUrl(env) + "/v2";
        serviceuserAlias.postConstruct();
        navAppCertAlias.postConstruct();
        JaxWsProxyFactoryBean clientFactory = new JaxWsProxyFactoryBean();
        clientFactory.setServiceClass(JournalV2.class);
        clientFactory.setAddress(endpointurl);
        clientFactory.setFeatures(Collections.singletonList(new WSAddressingFeature()));
        clientFactory.setOutInterceptors(Arrays.asList(
                new CxfTimeoutOutInterceptor(timeouts.getDefaultReceiveTimeoutms(), timeouts.getOperationsTimeouts()))
        );

        JournalV2 journalV2 = (JournalV2) clientFactory.create();
        stsConfig.configureSTS(journalV2);
        return journalV2;
    }

    public List<byte[]> getPng(long brevdataId) {
        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
        if(brevdata == null) return null;
        Dokumentvariant dokumentvariant = dokumentVariantRepository.findDokumentvariantByBrevdata(brevdata);
        if(dokumentvariant == null) return null;
        List<FilInfo> filInfos = filinfoRepository.findAllByDokumentvariant(dokumentvariant);
        if(filInfos == null) return null;
        return filInfos.stream().sorted(Comparator.comparing(FilInfo::getFilnavn)).filter(f -> f.getFiltypeKode() == FiltypeKode.PNG).collect(toList()).stream().map(FilInfo::getFil).collect(toList());
    }

    public GodkjentPdf getPdf(long brevdataId) throws EzbrevTechnicalException {
        Brevdata brevdata = brevdataRepository.findBrevdataByBrevdataId(brevdataId);
        Dokumentvariant dokumentvariant = dokumentVariantRepository.findDokumentvariantByBrevdata(brevdata);
        List<FilInfo> filInfos = filinfoRepository.findAllByDokumentvariant(dokumentvariant);
        List<byte[]> pdf = filInfos.stream().filter(f -> f.getFiltypeKode() == FiltypeKode.PDF).collect(toList()).stream().map(FilInfo::getFil).collect(toList());
        if (pdf.size() == 1){
            return GodkjentPdf.builder()
                    .pdf(pdf.get(0))
                    .godkjentAv(filinfoRepository.findOpprettetAv(filInfos.get(0).getFilInfoId()))
                    .godkjentDato(filinfoRepository.findOpprettetDato(filInfos.get(0).getFilInfoId()).toString())
                    .build();
        } else {
            throw new EzbrevTechnicalException("Finner ikke godkjent PDF.");
        }
    }
}
