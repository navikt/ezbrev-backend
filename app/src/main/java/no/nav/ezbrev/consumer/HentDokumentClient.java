package no.nav.ezbrev.consumer;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.domain.to.BestillResponse;
import no.nav.ezbrev.domain.to.JpDokId;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import javax.inject.Inject;

@Slf4j
@Service
public class HentDokumentClient {

    @Inject
    private HentDokumentConsumer hentDokumentConsumer;

    @Retryable(include = {EzbrevFunctionalException.class}, maxAttempts = 3, backoff = @Backoff(delay = 500, multiplier = 1))
    public BestillResponse hentRedigerbartDokument (JpDokId jpDokId, String env) throws EzbrevFunctionalException, EzbrevTechnicalException {
        log.info("Trying");
        return hentDokumentConsumer.getDokument(jpDokId.getJpId(),
                jpDokId.getDokId(),env);
    }
}
