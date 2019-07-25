/*
package no.nav.ezbrev.service;

import no.nav.ezbrev.config.mdc.MDCConstants;
import no.nav.ezbrev.domain.kode.FiltypeKode;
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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.MDC;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.IOException;
import java.util.Optional;

import static no.nav.ezbrev.utils.TestEzBrevDataUtil.BESKRIVELSE;
import static no.nav.ezbrev.utils.TestEzBrevDataUtil.BREVDATA_ID;
import static no.nav.ezbrev.utils.TestEzBrevDataUtil.DOKUMENTMAL_ID;
import static no.nav.ezbrev.utils.TestEzBrevDataUtil.DOKUMENTVARIANT_ID;
import static no.nav.ezbrev.utils.TestEzBrevDataUtil.GODKJENT_MILJOE;
import static no.nav.ezbrev.utils.TestEzBrevDataUtil.USER_ID;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


public class GodkjennServiceTest {


	private DokumentVariantRepository dokumentVariantRepository;

	private FilinfoRepository filinfoRepository;

	private BrevdataRepository brevdataRepository;

	@Mock
	private GodkjennService godkjennService;
	@Mock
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
		MDC.put(MDCConstants.USER_ID, USER_ID);
		when(brevdataRepository.save(any(Brevdata.class))).thenReturn(TestEzBrevDataUtil.createBrevData());

		when(dokumentVariantRepository.save(any(Dokumentvariant.class)))
				.thenReturn(TestEzBrevDataUtil.createDokumentVariant());

		when(brevdataRepository.findBrevdataByBrevdataId(TestEzBrevDataUtil.createGodkjenn().getBrevdataId())).thenReturn(Optional.of(TestEzBrevDataUtil.createBrevData()));

		when(filinfoRepository.save(any(FilInfo.class)))
				.thenReturn(TestEzBrevDataUtil.createFilinfo().filtypeKode(FiltypeKode.PDF).build());
		godkjennService = new GodkjennService(brevdataRepository, dokumentVariantRepository, filinfoRepository);
		pdfDokumentProdusertService= new PdfDokumentProdusertService(filinfoRepository);

	}


	@Test
	public void shouldGodkjennBrevData() throws EzbrevFunctionalException {


		godkjennService.godkjennBrevdata(TestEzBrevDataUtil.createGodkjenn());
		godkjennService.opprettPdf(TestEzBrevDataUtil.createGodkjenn(),TestEzBrevDataUtil.createDokumentVariant());

		verify(brevdataRepository).findBrevdataByBrevdataId(BREVDATA_ID);
		verify(dokumentVariantRepository).findDokumentvariantByBrevdata(any(Brevdata.class));
		verify(filinfoRepository).deleteAllByDokumentvariant(TestEzBrevDataUtil.createDokumentVariant());


	}


	@Test
	@DisplayName("Opprett og lagrer dokumentvariant")
	public void shouldCreateAndSaveDokumentVariant() throws IOException{

		Dokumentvariant dokumentvariant = TestEzBrevDataUtil.createDokumentVariant();
		dokumentvariant.setGodkjentAv(MDC.get(MDCConstants.USER_ID));

		Dokumentvariant dokumentvariantResponse=godkjennService.createAndSaveDokumentvariant(TestEzBrevDataUtil.createGodkjenn(),
				TestEzBrevDataUtil.createBrevData(), dokumentvariant);
		assertThat(dokumentvariantResponse.getDokumentvariantId(),is(DOKUMENTVARIANT_ID));
		assertThat(dokumentvariantResponse.getGodkjentMiljoe(),is(GODKJENT_MILJOE));
		assertThat(dokumentvariantResponse.getGodkjentAv(),is(USER_ID));
		assertThat(dokumentvariant.getBeskrivelse(),is(BESKRIVELSE));
		Brevdata brevdata=dokumentvariantResponse.getBrevdata();

		assertThat(brevdata.getBrevdataId(),is(BREVDATA_ID));
		assertThat(brevdata.getDokumentmal().getDokumentmalId(),is(DOKUMENTMAL_ID));
		assertThat(brevdata.getXmlInnhold(),is("test_document.pdf"));
		verify(dokumentVariantRepository).save(any(Dokumentvariant.class));



	}


	@Test
	@DisplayName("Opprett pdf fil fra godkjenn dokument og dokumentvariant")
	public void shouldOpprettPdfFraBrevData(){

		FilInfo filInfo = TestEzBrevDataUtil.createFilinfo().filtypeKode(FiltypeKode.PDF).build();
		godkjennService.opprettPdf(TestEzBrevDataUtil.createGodkjenn(),TestEzBrevDataUtil.createDokumentVariant());
		verify(filinfoRepository).save(any(FilInfo.class));

	}


}*/
