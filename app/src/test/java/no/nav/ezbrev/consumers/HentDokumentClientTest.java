package no.nav.ezbrev.consumers;

import no.nav.ezbrev.config.alias.NavAppCertAlias;
import no.nav.ezbrev.config.alias.ServiceuserAlias;
import no.nav.ezbrev.consumer.HentDokumentClient;
import no.nav.ezbrev.consumer.HentDokumentConsumer;
import no.nav.ezbrev.domain.to.BestillResponse;
import no.nav.ezbrev.domain.to.JournalPostDokumentInfo;
import no.nav.tjeneste.virksomhet.journal.v3.JournalV3;
import no.nav.tjeneste.virksomhet.journal.v3.informasjon.Variantformater;
import no.nav.tjeneste.virksomhet.journal.v3.meldinger.HentDokumentRequest;
import no.nav.tjeneste.virksomhet.journal.v3.meldinger.HentDokumentResponse;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.xml.ws.WebServiceContext;
import java.io.IOException;
import java.security.Principal;

import static no.nav.ezbrev.utils.TestEzBrevDataUtil.DOKUMENT_INFO_ID;
import static no.nav.ezbrev.utils.TestEzBrevDataUtil.GODKJENT_MILJOE;
import static no.nav.ezbrev.utils.TestEzBrevDataUtil.JOURNALPOST_ID;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.IsInstanceOf.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class HentDokumentClientTest {

	private String ENDPOINT_URL ="https://localhost/services/journal/v3";

	@Mock
	private HentDokumentConsumer hentDokumentConsumer;

	@Mock
	private JournalV3 mockJournalV3;

	@Mock
	private JaxWsProxyFactoryBean mockJaxWsProxyFactoryBean;


	private JournalPostDokumentInfo journalPostDokumentInfo;

	@InjectMocks
	private HentDokumentClient hentDokumentClient;

	private ServiceuserAlias serviceuserAlias;
	private NavAppCertAlias navAppCertAlias;



	@BeforeEach
	public void setUp(){
		//when(webServiceContextMock.getUserPrincipal()).thenReturn(principalMock);
		serviceuserAlias = new ServiceuserAlias("user","password");

		navAppCertAlias= NavAppCertAlias.builder()
				.keystore("keystore")
				.keystorealias("keystorealias")
				.password("passwor")
				.build();
	}


	@Test
	@DisplayName("Hent Redigerbarg dokument")
	@Disabled
	public void shouldHentREdigerbartDokument() throws  Exception{


		when(mockJaxWsProxyFactoryBean.create()).thenReturn(any(JournalV3.class));
		HentDokumentResponse hentDokumentResponse = new HentDokumentResponse();
		HentDokumentRequest hentDokumentRequest = new HentDokumentRequest();
		when(mockJournalV3.hentDokument(hentDokumentRequest)).thenReturn(hentDokumentResponse);
		serviceuserAlias.postConstruct();
		navAppCertAlias.postConstruct();
		journalPostDokumentInfo=JournalPostDokumentInfo.builder()
				.journalpostId(JOURNALPOST_ID)
				.dokumentId(DOKUMENT_INFO_ID)
				.metawriteUrl("http://metaforce.no")
				.build();

		when(hentDokumentConsumer.getDokument(journalPostDokumentInfo.getJournalpostId(),
				journalPostDokumentInfo.getDokumentId(),GODKJENT_MILJOE))
				.thenReturn(createBestillResponse());

		BestillResponse response = hentDokumentClient.hentRedigerbartDokument(journalPostDokumentInfo,GODKJENT_MILJOE);

		assertThat(response.getDokumentInfoId(),is(DOKUMENT_INFO_ID));
		assertThat(response.getJournalpostId(),is(JOURNALPOST_ID));


	}

	private BestillResponse createBestillResponse(){

		return BestillResponse.builder()
				.dokumentInfoId(DOKUMENT_INFO_ID)
				.journalpostId(JOURNALPOST_ID)
				.mimetype("application/pdf")
				.metawriteUri("http://localhost/metawire")
				.document("filnavn".getBytes())
				.build();
	}
}
