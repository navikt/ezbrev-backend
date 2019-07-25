package no.nav.ezbrev.consumer;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.domain.to.BestillResponse;
import no.nav.ezbrev.domain.to.JournalPostDokumentInfo;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevFunctionalIoException;
import no.nav.ezbrev.monitor.MetricUtils;
import no.nav.ezbrev.monitor.Monitor;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;


@Slf4j
@Component
public class HentDokumentClient {

    private  final HentDokumentConsumer hentDokumentConsumer;
    private final MetricUtils metricUtils;

    public HentDokumentClient(HentDokumentConsumer hentDokumentConsumer, MetricUtils metricUtils) {
        this.hentDokumentConsumer = hentDokumentConsumer;
        this.metricUtils=metricUtils;

    }

    @Retryable(include = {EzbrevFunctionalException.class}, maxAttempts = 3, backoff = @Backoff(delay = 500, multiplier = 1))
    @Monitor(value = "ezbrev_request",extraTags = {"process_code","hentRedigerbartDokument"},percentiles = {0.5,0.95})
    public BestillResponse hentRedigerbartDokument (JournalPostDokumentInfo journalPostDokumentInfo, String env) throws EzbrevFunctionalIoException {
        return hentDokumentConsumer.getDokument(journalPostDokumentInfo.getJournalpostId(),
                journalPostDokumentInfo.getDokumentId(),env);
    }
}
