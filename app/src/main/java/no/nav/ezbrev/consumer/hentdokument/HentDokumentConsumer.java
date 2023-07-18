package no.nav.ezbrev.consumer.hentdokument;

import no.nav.ezbrev.consumer.multienv.Environment;
import no.nav.ezbrev.domain.to.BestillResponse;
import no.nav.ezbrev.exception.EzbrevFunctionalException;


public interface HentDokumentConsumer {
	BestillResponse getDokument(String journalpostId, String dokumentId, Environment env) throws EzbrevFunctionalException;
}
