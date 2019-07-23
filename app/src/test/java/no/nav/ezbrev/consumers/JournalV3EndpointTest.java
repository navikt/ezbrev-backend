package no.nav.ezbrev.consumers;


import no.nav.ezbrev.config.cxf.JournalV3Config;
import no.nav.tjeneste.virksomhet.journal.v3.JournalV3;
import no.nav.tjeneste.virksomhet.journal.v3.informasjon.Variantformater;
import no.nav.tjeneste.virksomhet.journal.v3.meldinger.HentDokumentRequest;
import no.nav.tjeneste.virksomhet.journal.v3.meldinger.HentDokumentResponse;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.notNullValue;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = JournalV3Config.class)
public class JournalV3EndpointTest {


	protected JournalV3 journalV3;

	private HentDokumentRequest request = new HentDokumentRequest();

	@Test
	@Disabled
	public void shouldJournalV3AllowHentDokument() throws Exception{


		HentDokumentRequest hentDokumentRequest = new HentDokumentRequest();

		Variantformater variantformater= new Variantformater();
		variantformater.setValue("ARKIV");
		hentDokumentRequest.setVariantformat(variantformater);
		HentDokumentResponse hentDokumentResponse =journalV3.hentDokument(hentDokumentRequest);
		assertThat(hentDokumentResponse.getDokument(),notNullValue());


	}


}
