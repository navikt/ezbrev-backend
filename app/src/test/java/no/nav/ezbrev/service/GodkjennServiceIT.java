/*
package no.nav.ezbrev.service;

import no.nav.ezbrev.domain.objects.Dokumentvariant;
import no.nav.ezbrev.domain.to.Godkjenn;
import no.nav.ezbrev.pdf.service.PdfDokumentProdusertService;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.DokumentVariantRepository;
import no.nav.ezbrev.repository.FilinfoRepository;
import no.nav.ezbrev.utils.TestEzBrevDataUtil;
import no.nav.ezbrev.utils.TestUtils;
import no.nav.freg.security.oidc.auth.common.OidcTokenAuthentication;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.inject.Inject;
import java.io.IOException;

import static no.nav.ezbrev.utils.TestEzBrevDataUtil.DOKUMENTVARIANT_ID;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.Is.is;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;


public class GodkjennServiceIT {

	@Mock
	private DokumentVariantRepository dokumentVariantRepository;

	@Mock
	private FilinfoRepository filinfoRepository;

	@Mock
	private BrevdataRepository brevdataRepository;
	@Inject
	private GodkjennService godkjennService;
	private  byte[] pdfByteArray;
	private Godkjenn godkjenn;
	private PdfDokumentProdusertService pdfDokumentProdusertService;

	@BeforeEach
	public void setUp() throws IOException {
		OidcTokenAuthentication authentication = new OidcTokenAuthentication(
				"principalTest",
				"issuerTest",
				"idTokenTest",
				"consumerTokentest",
				null);
		SecurityContextHolder.getContext().setAuthentication(authentication);
		pdfDokumentProdusertService= new PdfDokumentProdusertService(filinfoRepository);
		pdfByteArray = TestUtils.classpathToByte("test_document.pdf");
	}


	@AfterEach
	public void cleanUp(){
		dokumentVariantRepository.deleteAll();
		filinfoRepository.deleteAll();
		brevdataRepository.deleteAll();
	}

	@Test
	@DisplayName("Opprett og lage dokumentvariant")
	@Disabled
	public void shouldOpprettOgLageDokumentVariant() throws IOException{

		Dokumentvariant dokumentvariant = TestEzBrevDataUtil.createDokumentVariant();

		when(dokumentVariantRepository.save(any(Dokumentvariant.class))).thenReturn(dokumentvariant);
	//	doReturn(TestEzBrevDataUtil.createDokumentVariant()).when(dokumentVariantRepository).findAllByDokumentvariantId(DOKUMENTVARIANT_ID);
		dokumentvariant =  godkjennService.createAndSaveDokumentvariant(TestEzBrevDataUtil.createGodkjenn(),TestEzBrevDataUtil.createBrevData(),
				dokumentvariant);

		Dokumentvariant result=dokumentVariantRepository.findAllByDokumentvariantId(dokumentvariant.getDokumentvariantId());

		assertThat(result.getDokumentvariantId(),is(DOKUMENTVARIANT_ID));




	}



}
*/
