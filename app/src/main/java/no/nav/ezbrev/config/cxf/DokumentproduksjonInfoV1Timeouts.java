package no.nav.ezbrev.config.cxf;


import static no.nav.tjeneste.domene.brevogarkiv.dokumentproduksjoninfo.v1.DokumentproduksjonInfoV1_Service.SERVICE;

//SERVICE;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import javax.xml.namespace.QName;
import java.util.HashMap;
import java.util.Map;

/**
 * @author Joakim Bjørnstad, Jbit AS
 */
@Setter
@ToString
@Slf4j
@Configuration
public class DokumentproduksjonInfoV1Timeouts {
    @Value("${dokprod.ArkiverDokumentproduksjon_v1.defaultreceivetimeoutms:#{null}}")
    @Getter
    private Long defaultReceiveTimeoutms;

    @Value("${dokprod.ArkiverDokumentproduksjon_v1.oppdaterJournalpostArkiverDokument.receivetimeoutms:#{null}}")
    private Long oppdaterJournalpostArkiverDokumentReceivetimeoutms;

    @Value("${dokprod.ArkiverDokumentproduksjon_v1.fjernFerdigstiltDokument.receivetimeoutms:#{null}}")
    private Long fjernFerdigstiltDokumentReceivetimeoutms;

    @Value("${dokprod.ArkiverDokumentproduksjon_v1.settDatoSendt.receivetimeoutms:#{null}}")
    private Long settDatoSendtReceivetimeoutms;

    @Value("${dokprod.ArkiverDokumentproduksjon_v1.opprettJournalpostArkiverDokument.receivetimeoutms:#{null}}")
    private Long opprettJournalpostArkiverDokumentReceivetimeoutms;

    @Value("${dokprod.ArkiverDokumentproduksjon_v1.ferdigstillJournalpost.receivetimeoutms:#{null}}")
    private Long ferdigstillJournalpostReceivetimeoutms;

    @Value("${dokprod.ArkiverDokumentproduksjon_v1.avbrytJournalpost.receivetimeoutms:#{null}}")
    private Long avbrytJournalpostReceivetimeoutms;

    @Value("${dokprod.ArkiverDokumentproduksjon_v1.arkiverVedlegg.receivetimeoutms:#{null}}")
    private Long arkiverVedleggReceivetimeoutms;

    @Value("${dokprod.ArkiverDokumentproduksjon_v1.opprettJournalpost.receivetimeoutms:#{null}}")
    private Long opprettJournalpostReceivetimeoutms;

    @Value("${dokprod.ArkiverDokumentproduksjon_v1.knyttDokumentTilJournalpostSomVedlegg.receivetimeoutms:#{null}}")
    private Long knyttDokumentTilJournalpostSomVedleggReceivetimeoutms;

    @Value("${dokprod.ArkiverDokumentproduksjon_v1.avbrytVedlegg.receivetimeoutms:#{null}}")
    private Long avbrytVedleggReceivetimeoutms;

    @Value("${dokprod.ArkiverDokumentproduksjon_v1.ping.receivetimeoutms:#{null}}")
    private Long pingReceivetimeoutms;

    public Map<QName, Long> getOperationsTimeouts() {
        Map<QName, Long> map = new HashMap<>();
        map.put(new QName(SERVICE.getNamespaceURI(), "oppdaterJournalpostArkiverDokument"), oppdaterJournalpostArkiverDokumentReceivetimeoutms);
        map.put(new QName(SERVICE.getNamespaceURI(), "fjernFerdigstiltDokument"), fjernFerdigstiltDokumentReceivetimeoutms);
        map.put(new QName(SERVICE.getNamespaceURI(), "settDatoSendt"), settDatoSendtReceivetimeoutms);
        map.put(new QName(SERVICE.getNamespaceURI(), "opprettJournalpostArkiverDokument"), opprettJournalpostArkiverDokumentReceivetimeoutms);
        map.put(new QName(SERVICE.getNamespaceURI(), "ferdigstillJournalpost"), ferdigstillJournalpostReceivetimeoutms);
        map.put(new QName(SERVICE.getNamespaceURI(), "avbrytJournalpost"), avbrytJournalpostReceivetimeoutms);
        map.put(new QName(SERVICE.getNamespaceURI(), "arkiverVedlegg"), arkiverVedleggReceivetimeoutms);
        map.put(new QName(SERVICE.getNamespaceURI(), "opprettJournalpost"), opprettJournalpostReceivetimeoutms);
        map.put(new QName(SERVICE.getNamespaceURI(), "knyttDokumentTilJournalpostSomVedlegg"), knyttDokumentTilJournalpostSomVedleggReceivetimeoutms);
        map.put(new QName(SERVICE.getNamespaceURI(), "avbrytVedlegg"), avbrytVedleggReceivetimeoutms);
        map.put(new QName(SERVICE.getNamespaceURI(), "ping"), pingReceivetimeoutms);
        return map;
    }

    @PostConstruct
    public void postConstruct() {
        log.info("ArkiverDokumentproduksjonV1 timeout values. " + this);
    }
}