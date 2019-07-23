package no.nav.ezbrev.consumer;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.domain.to.BestillResponse;
import no.nav.ezbrev.domain.to.JournalPostDokumentInfo;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevFunctionalIoException;
import no.nav.ezbrev.monitor.Monitor;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

import static no.nav.ezbrev.monitor.MetricUtils.EZBREV_REQUEST_FUNCTIONAL_COUNTER;


@Slf4j
@Service
public class HentDokumentClient {

    private  final HentDokumentConsumer hentDokumentConsumer;
    private static final AtomicInteger hentRedigerbartDokumentGauge= new AtomicInteger(0);

    public HentDokumentClient(HentDokumentConsumer hentDokumentConsumer, MeterRegistry meterRegistry) {
        this.hentDokumentConsumer = hentDokumentConsumer;

        Gauge.builder(EZBREV_REQUEST_FUNCTIONAL_COUNTER, hentRedigerbartDokumentGauge, AtomicInteger::get)
                .tag("beskrivelse","Hent Redigerbart Dokument")
                .tag("variantformater","ARKIV")
                .register(meterRegistry);
    }

    @Retryable(include = {EzbrevFunctionalException.class}, maxAttempts = 3, backoff = @Backoff(delay = 500, multiplier = 1))
    @Monitor(value = "ezbrev_consumer_request",extraTags = {"consumer","dokarkiv","process_code","hentRedigerbartDokument"},percentiles = {0.5,0.95})
    public BestillResponse hentRedigerbartDokument (JournalPostDokumentInfo journalPostDokumentInfo, String env) throws EzbrevFunctionalIoException {
        hentRedigerbartDokumentGauge.incrementAndGet();
        return hentDokumentConsumer.getDokument(journalPostDokumentInfo.getJournalpostId(),
                journalPostDokumentInfo.getDokumentId(),env);
    }
}
