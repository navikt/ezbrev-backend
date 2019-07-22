package no.nav.ezbrev.controller;

import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.DokumentVariantRepository;
import no.nav.ezbrev.repository.DokumentmalRepository;
import no.nav.ezbrev.repository.FilinfoRepository;
import no.nav.ezbrev.repository.MaskRepository;
import org.junit.jupiter.api.BeforeEach;

import static org.mockito.Mockito.mock;

public class AdminControllerTest {




	private BrevdataRepository brevdataRepository;
	private MaskRepository maskRepository;
	private DokumentVariantRepository dokumentVariantRepository;
	private DokumentmalRepository dokumentmalRepository;
	private FilinfoRepository filinfoRepository;

	@BeforeEach
	public void setUp(){

		brevdataRepository=mock(BrevdataRepository.class);
		maskRepository=mock(MaskRepository.class);
		dokumentVariantRepository=mock(DokumentVariantRepository.class);
		dokumentmalRepository=mock(DokumentmalRepository.class);
		filinfoRepository=mock(FilinfoRepository.class);

	}





}
