package no.nav.ezbrev.consumer.hentdokument;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.consumer.multienv.Environment;
import no.nav.ezbrev.domain.to.BestillResponse;
import no.nav.ezbrev.domain.to.JournalPostDokumentInfo;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class HentDokumentClient {

	private final HentDokumentConsumer hentDokumentConsumer;

	public HentDokumentClient(HentDokumentConsumer hentDokumentConsumer) {
		this.hentDokumentConsumer = hentDokumentConsumer;
	}

	@Retryable(retryFor = EzbrevFunctionalException.class, backoff = @Backoff(delay = 500, multiplier = 1))
	public BestillResponse hentRedigerbartDokument(JournalPostDokumentInfo journalPostDokumentInfo, Environment env) throws EzbrevFunctionalException {

		return hentDokumentConsumer.getDokument(journalPostDokumentInfo.getJournalpostId(), journalPostDokumentInfo.getDokumentId(), env);
	}
}
