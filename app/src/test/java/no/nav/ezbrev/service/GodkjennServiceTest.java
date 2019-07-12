package no.nav.ezbrev.service;

import no.nav.ezbrev.config.RepositoryConfig;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.DokumentVariantRepository;
import no.nav.ezbrev.repository.FilinfoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

import javax.inject.Inject;

@ContextConfiguration(classes = RepositoryConfig.class)
@ActiveProfiles("itest")
@DataJpaTest
public class GodkjennServiceTest {


	@Inject
	private DokumentVariantRepository dokumentVariantRepository;

	@Inject
	private FilinfoRepository filinfoRepository;

	@Inject
	private BrevdataRepository brevdataRepository;

	@BeforeEach
	public void setUp(){

	}

	@BeforeEach
	public void cleanup(){
		dokumentVariantRepository.deleteAll();
		filinfoRepository.deleteAll();
		brevdataRepository.deleteAll();
	}





}