package no.nav.ezbrev.consumer;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.Service.fasit.DokprodVersion;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v2.binding.*;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v2.meldinger.ProduserRedigerbartDokumentResponse;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v2.informasjon.*;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v2.meldinger.ProduserIkkeredigerbartDokumentRequest;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v2.meldinger.ProduserIkkeredigerbartDokumentResponse;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v2.meldinger.ProduserRedigerbartDokumentRequest;
import no.nav.tjeneste.virksomhet.journal.v2.HentDokument;
import org.apache.cxf.endpoint.Client;
import org.apache.cxf.frontend.ClientProxy;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import no.nav.ezbrev.domain.to.BestillResponse;

import no.nav.ezbrev.domain.to.Bestill;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.inject.Inject;
import javax.xml.namespace.QName;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.ws.BindingProvider;
import java.io.IOException;
import java.io.StringReader;
import java.util.regex.Pattern;

@Slf4j
@Component
public class DokprodConsumer {

    //Adresse
    public static final String ADRESSE_LINJE_1 = "Svingen";
    public static final String ADRESSE_LINJE_2 = "Rundtom";
    public static final String ADRESSE_LINJE_3 = "Sirkelen";
    public static final String POSTSTED = "Oslo";
    public static final String LANDKODE = "NO";
    public static final String POSTNUMMER = "0123";

    private static final Pattern PATTERN = Pattern.compile(".+\".*leaseid=(.+?)[ \"].*");

    @Inject
    private FasitConsumer fasitConsumer;

    @Inject
    private DokprodV2Client dokprodV2Client;

    @Inject
    private HentDokumentConsumer hentDokumentConsumer;

    @Inject
    private MetawriteConsumer metawriteConsumer;

    public DokprodConsumer() {
    }

    public BestillResponse bestill(String env, Bestill bestill)
            throws EzbrevFunctionalException, EzbrevTechnicalException {
        System.out.println(bestill);
        if (bestill.isBrevmalIsRedigerbar()){ //&& bestill.getBrevmal().endsWith("r")){
            ProduserRedigerbartDokumentResponse redigerbartDokumentResponse = bestillRedigertbart(env,bestill);
            if (bestill.isRediger()){
                return BestillResponse.builder()
                        .journalpostId(redigerbartDokumentResponse.getJournalpostId())
                        .dokumentInfoId(redigerbartDokumentResponse.getDokumentId())
                        .metawriteUri(fixURI(redigerbartDokumentResponse.getMetaforceURI()))
                        .build();
            } else {
                log.info("finalize document");
                metawriteConsumer.finalizeMetaforceDocument(env, redigerbartDokumentResponse.getMetaforceURI());
                return hentDokumentConsumer.getDokument(redigerbartDokumentResponse.getJournalpostId(),
                        redigerbartDokumentResponse.getDokumentId(),env);
            }
        } else {
            ProduserIkkeredigerbartDokumentResponse ikkeredigerbartDokumentResponse = bestillIkkeRedigertbart(env, bestill);
            return hentDokumentConsumer.getDokument(ikkeredigerbartDokumentResponse.getJournalpostId(),
                    ikkeredigerbartDokumentResponse.getDokumentId(),env);
        }
    }

    private ProduserIkkeredigerbartDokumentResponse bestillIkkeRedigertbart(String env, Bestill bestill)
            throws EzbrevFunctionalException, EzbrevTechnicalException {
        log.info(String.format("Processing request for dokprodv2"));
        ProduserIkkeredigerbartDokumentRequest request = new ProduserIkkeredigerbartDokumentRequest();
        request.setDokumentbestillingsinformasjon(createBestillingsInformasjon(createPerson("adsad"), bestill.getBrevmal(), true));
        try{
            request.setBrevdata(createDomElement(bestill.getXml()));
        } catch (IllegalStateException e){
            e.printStackTrace();
            throw new EzbrevFunctionalException(
                    String.format("Kunne ikke parse XML."), e,
                    "Ugyldig XML", HttpStatus.BAD_REQUEST);
        }
        try {
            return dokprodV2Client.getClient(env).produserIkkeredigerbartDokument(request);
        } catch (ProduserIkkeredigerbartDokumentDokumentErRedigerbart produserIkkeredigerbartDokumentDokumentErRedigerbart) {
            produserIkkeredigerbartDokumentDokumentErRedigerbart.printStackTrace();
            throw new EzbrevTechnicalException();
        } catch (ProduserIkkeredigerbartDokumentDokumentErVedlegg produserIkkeredigerbartDokumentDokumentErVedlegg) {
            produserIkkeredigerbartDokumentDokumentErVedlegg.printStackTrace();
            throw new EzbrevTechnicalException();
        }
    }

    private ProduserRedigerbartDokumentResponse bestillRedigertbart(String env, Bestill bestill)
            throws EzbrevFunctionalException, EzbrevTechnicalException {
        log.info(String.format("Processing request for dokprodv2"));
        ProduserRedigerbartDokumentRequest request = new ProduserRedigerbartDokumentRequest();
        request.setDokumentbestillingsinformasjon(createBestillingsInformasjon(createPerson("adsad"), bestill.getBrevmal(), true));
        request.setBrevdata(createDomElement(bestill.getXml()));
        try {
            request.setBrevdata(createDomElement(bestill.getXml()));
        } catch (IllegalStateException e){
            e.printStackTrace();
            throw new EzbrevFunctionalException(
                    String.format("Kunne ikke parse XML."), e,
                            "Ugyldig XML", HttpStatus.BAD_REQUEST);
        }
        try {
            return dokprodV2Client.getClient(env).produserRedigerbartDokument(request);
        } catch (ProduserRedigerbartDokumentDokumentIkkeRedigerbart produserRedigerbartDokumentDokumentIkkeRedigerbart) {
            produserRedigerbartDokumentDokumentIkkeRedigerbart.printStackTrace();
            throw new EzbrevTechnicalException();
        } catch (ProduserRedigerbartDokumentDokumentErVedlegg produserRedigerbartDokumentDokumentErVedlegg) {
            produserRedigerbartDokumentDokumentErVedlegg.printStackTrace();
            throw new EzbrevTechnicalException();
        }
    }

    private Element createDomElement(String fletteDataXml) throws IllegalStateException {
        DocumentBuilder documentBuilder;
        Document parse;

        try {
            documentBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            parse = documentBuilder.parse(new InputSource(new StringReader(fletteDataXml)));
        } catch (SAXException | ParserConfigurationException | IOException e) {
            throw new IllegalStateException("Could not parse: " + fletteDataXml, e);
        }

        if (parse != null) {
            return parse.getDocumentElement();
        } else {
            throw new IllegalStateException("Could not parse: " + fletteDataXml);
        }
    }

    private String fixURI(String uri){
        uri = uri.replace("\\","");
        uri = uri.replace("\"","");
        return uri + " ConfigSuffix=t5";
    }

    private static Dokumentbestillingsinformasjon createBestillingsInformasjon(Aktoer aktoer, String dokumentTypeId, boolean ferdigstillForsendelse) {
        Dokumentbestillingsinformasjon info = new Dokumentbestillingsinformasjon();

        info.setFerdigstillForsendelse(ferdigstillForsendelse);
        info.setDokumenttypeId(dokumentTypeId);

        Fagsystemer bestillendeFagsystem = createFagsystemer("AO01");
        info.setBestillendeFagsystem(bestillendeFagsystem);
        info.setSakstilhoerendeFagsystem(bestillendeFagsystem);

        info.setDokumenttilhoerendeFagomraade(createFagomraader("GEN"));

        info.setMottaker(aktoer);
        info.setBruker(aktoer);

        info.setAdresse(createNorskPostaddresse());

        info.setJournalsakId("1");
        info.setJournalfoerendeEnhet("enhet");
        info.setSaksbehandlernavn("Saksbehandler");

        return info;
    }

    private static NorskPostadresse createNorskPostaddresse() {
        NorskPostadresse adresse = new NorskPostadresse();
        adresse.setAdresselinje1(ADRESSE_LINJE_1);
        adresse.setAdresselinje2(ADRESSE_LINJE_2);
        adresse.setAdresselinje3(ADRESSE_LINJE_3);
        adresse.setPoststed(POSTSTED);
        adresse.setPostnummer(POSTNUMMER);

        Landkoder landkoder = new Landkoder();
        landkoder.setValue(LANDKODE);
        adresse.setLand(landkoder);
        return adresse;
    }

    private static Fagsystemer createFagsystemer(String value) {
        Fagsystemer fagsystemer = new Fagsystemer();
        fagsystemer.setValue(value);
        return fagsystemer;
    }

    private static Fagomraader createFagomraader(String value) {
        Fagomraader fagomraader = new Fagomraader();
        fagomraader.setValue(value);
        return fagomraader;
    }

    private static Person createPerson(String name) {
        Person person = new Person();
        person.setNavn(name);
        person.setIdent("***gammelt_fnr***");
        return person;
    }

}