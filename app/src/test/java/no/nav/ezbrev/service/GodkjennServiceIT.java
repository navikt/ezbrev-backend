/*
package no.nav.ezbrev.service;

import no.nav.ezbrev.config.RepositoryConfig;
import no.nav.ezbrev.domain.objects.Dokumentvariant;
import no.nav.ezbrev.domain.to.Godkjenn;
import no.nav.ezbrev.pdf.service.PdfDokumentProdusertService;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.DokumentVariantRepository;
import no.nav.ezbrev.repository.FilinfoRepository;
import no.nav.ezbrev.utils.TestEzBrevDataUtil;
import no.nav.ezbrev.utils.TestUtils;
import no.nav.freg.security.oidc.auth.common.OidcTokenAuthentication;
import org.junit.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.runner.RunWith;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;

import javax.inject.Inject;
import java.io.IOException;

import static no.nav.ezbrev.utils.TestEzBrevDataUtil.DOKUMENTVARIANT_ID;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.Is.is;

@RunWith(SpringRunner.class)
@ContextConfiguration(classes = {RepositoryConfig.class,
		BrevdataRepository.class,
		DokumentVariantRepository.class,
		FilinfoRepository.class
})
@ActiveProfiles("itest")
@DataJpaTest
public class GodkjennServiceIT {

	@Inject
	private DokumentVariantRepository dokumentVariantRepository;

	@Inject
	private FilinfoRepository filinfoRepository;

	@Inject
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


	@BeforeEach
	public void cleanUp(){
		dokumentVariantRepository.deleteAll();
		filinfoRepository.deleteAll();
		brevdataRepository.deleteAll();
	}

	@Test
	@DisplayName("")
	@Disabled
	public void shouldOpprettOgLageDokumentVariant() throws IOException{
		godkjenn = TestEzBrevDataUtil.createGodkjenn()
				.pdf(pdfByteArray)
				.pngPages(pdfDokumentProdusertService.konverterPdfToImage(pdfByteArray))
				.build();

		Dokumentvariant dokumentvariant =  godkjennService.createAndSaveDokumentvariant(godkjenn,TestEzBrevDataUtil.createBrevData(),
				TestEzBrevDataUtil.createDokumentVariant());

		Dokumentvariant result=dokumentVariantRepository.findAllByDokumentvariantId(dokumentvariant.getDokumentvariantId());

		assertThat(result.getDokumentvariantId(),is(DOKUMENTVARIANT_ID));




	}



}
*/
