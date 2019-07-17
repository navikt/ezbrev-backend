package no.nav.ezbrev.service;

import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Dokumentvariant;
import no.nav.ezbrev.domain.objects.FilInfo;
import no.nav.ezbrev.domain.to.Godkjenn;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.pdf.service.PdfDokumentProdusertService;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.DokumentVariantRepository;
import no.nav.ezbrev.repository.FilinfoRepository;
import no.nav.ezbrev.utils.TestEzBrevDataUtil;
import no.nav.ezbrev.utils.TestUtils;
import no.nav.freg.security.oidc.auth.common.OidcTokenAuthentication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;


import java.io.IOException;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class GodkjennServiceTest {


	private DokumentVariantRepository dokumentVariantRepository;

	private FilinfoRepository filinfoRepository;

	private BrevdataRepository brevdataRepository;

	private GodkjennService godkjennService;
	private PdfDokumentProdusertService pdfDokumentProdusertService;
	private  byte[] pdfByteArray;
	private Godkjenn godkjenn;

	@BeforeEach
	public void setUp() throws IOException{

		OidcTokenAuthentication authentication = new OidcTokenAuthentication(
				"principalTest",
				"issuerTest",
				"idTokenTest",
				"consumerTokenTest",
				null);
		SecurityContextHolder.getContext().setAuthentication(authentication);

		pdfByteArray = TestUtils.classpathToByte("test_document.pdf");
		dokumentVariantRepository = mock(DokumentVariantRepository.class);
		filinfoRepository = mock(FilinfoRepository.class);
		brevdataRepository = mock(BrevdataRepository.class);

		when(brevdataRepository.save(any(Brevdata.class))).thenReturn(TestEzBrevDataUtil.createBrevData());

		when(dokumentVariantRepository.save(any(Dokumentvariant.class))).thenReturn(TestEzBrevDataUtil.createDokumentVariant());

		when(filinfoRepository.save(any(FilInfo.class)))
				.thenReturn(TestEzBrevDataUtil.createFilinfo().fil(TestUtils.classpathToByte("test_document.pdf")).build());

		godkjennService = new GodkjennService(brevdataRepository, dokumentVariantRepository, filinfoRepository);
		pdfDokumentProdusertService= new PdfDokumentProdusertService(filinfoRepository);
		godkjenn = TestEzBrevDataUtil.createGodkjenn()
				.pdf(pdfByteArray)
				.pngPages(pdfDokumentProdusertService.konverterPdfToImage(pdfByteArray))
				.build();
	}


	@Test
	@Disabled
	public void shouldGodkjennBrevData() throws EzbrevFunctionalException, IOException {

		godkjennService.godkjennBrevdata(TestEzBrevDataUtil.createGodkjenn()
				.pdf(pdfByteArray)
		.pngPages(pdfDokumentProdusertService.konverterPdfToImage(pdfByteArray)).build());
		verify(brevdataRepository).save(any(Brevdata.class));


	}


	@Test
	public void shouldCreateAndSaveDokumentVariant() throws IOException{

		godkjennService.createAndSaveDokumentvariant(TestEzBrevDataUtil.createGodkjenn().pdf(pdfByteArray)
				.pngPages(pdfDokumentProdusertService.konverterPdfToImage(pdfByteArray)).build(),
				TestEzBrevDataUtil.createBrevData(), TestEzBrevDataUtil.createDokumentVariant());
		verify(dokumentVariantRepository).save(any(Dokumentvariant.class));

	}


	@Test
	public void shouldOpprettPngBildeFraPdfEllerPdf(){

		godkjennService.opprettPngs(godkjenn,TestEzBrevDataUtil.createDokumentVariant());

		verify(filinfoRepository).save(any(FilInfo.class));
	}


}