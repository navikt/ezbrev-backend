package no.nav.ezbrev.consumers;

import no.nav.ezbrev.consumer.DokumentkatalogAdminRestConsumer;
import no.nav.ezbrev.consumer.HentDokumentClient;
import no.nav.ezbrev.consumer.HentDokumentConsumer;
import no.nav.ezbrev.consumer.dokprod.DokprodV3Client;
import no.nav.ezbrev.consumer.metaforce.MetawriteConsumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

public class DokProdConsumerTest {

	@Mock
	private DokprodV3Client dokprodV3Client;
	@Mock
	private MetawriteConsumer metawriteConsumer;
	@Mock
	private DokumentkatalogAdminRestConsumer dokumentkatalogAdmin;
	@Mock
	private HentDokumentClient hentConsumerUtil;

	@BeforeEach
	public void setUp(){

	}


}
