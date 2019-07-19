package no.nav.ezbrev.consumers;

import no.nav.ezbrev.consumer.HentDokumentClient;
import no.nav.ezbrev.consumer.HentDokumentConsumer;
import no.nav.ezbrev.domain.to.BestillResponse;
import no.nav.ezbrev.domain.to.JournalPostDokumentInfo;
import no.nav.ezbrev.exception.EzbrevFunctionalIoException;
import no.nav.ezbrev.utils.TestEzBrevDataUtil;
import no.nav.tjeneste.virksomhet.journal.v3.JournalV3;
import no.nav.tjeneste.virksomhet.journal.v3.informasjon.Variantformater;
import no.nav.tjeneste.virksomhet.journal.v3.meldinger.HentDokumentRequest;
import no.nav.tjeneste.virksomhet.journal.v3.meldinger.HentDokumentResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.io.IOException;

import static no.nav.ezbrev.utils.TestEzBrevDataUtil.DOKUMENT_INFO_ID;
import static no.nav.ezbrev.utils.TestEzBrevDataUtil.GODKJENT_MILJOE;
import static no.nav.ezbrev.utils.TestEzBrevDataUtil.JOURNALPOST_ID;
import static org.hamcrest.CoreMatchers.any;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.when;


public class HentDokumentClientTest {

	@Mock
	private HentDokumentConsumer hentDokumentConsumer;

	@Mock
	private JournalV3 mockJournalV3;

	private JournalPostDokumentInfo journalPostDokumentInfo;


	private HentDokumentRequest hentDokumentRequest;
	private HentDokumentResponse hentDokumentResponse;
	private Variantformater variantformater;

	@InjectMocks
	private HentDokumentClient hentDokumentClient;

	@BeforeEach
	public void setUp() throws Exception{


		hentDokumentRequest= new HentDokumentRequest();
		hentDokumentResponse = new HentDokumentResponse();
		hentDokumentRequest.setDokumentId(DOKUMENT_INFO_ID);
		hentDokumentRequest.setJournalpostId(JOURNALPOST_ID);
		variantformater.setValue("ARKIV");
		hentDokumentRequest.setVariantformat(variantformater);

		when(mockJournalV3.hentDokument(hentDokumentRequest)).thenReturn(hentDokumentResponse);
	}


	@Test
	@DisplayName("Hent Redigerbarg dokument")
	@Disabled
	public void shouldHentREdigerbartDokument() throws IOException {

		journalPostDokumentInfo=JournalPostDokumentInfo.builder()
				.journalpostId(JOURNALPOST_ID)
				.dokumentId(DOKUMENT_INFO_ID)
				.metawriteUrl("http://metaforce.no")
				.build();
		when(hentDokumentConsumer.getDokument(JOURNALPOST_ID,DOKUMENT_INFO_ID,GODKJENT_MILJOE)).thenReturn(TestEzBrevDataUtil.createBestillResponse());

		BestillResponse response = hentDokumentClient.hentRedigerbartDokument(journalPostDokumentInfo,GODKJENT_MILJOE);

		assertThat(response.getDokumentInfoId(),is(DOKUMENT_INFO_ID));
		assertThat(response.getJournalpostId(),is(JOURNALPOST_ID));


	}
}
