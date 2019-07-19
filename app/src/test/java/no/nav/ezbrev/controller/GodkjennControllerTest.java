package no.nav.ezbrev.controller;


import no.nav.ezbrev.consumer.HentDokumentConsumer;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.to.Godkjenn;
import no.nav.ezbrev.domain.to.GodkjennResponse;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.service.GodkjennService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;

import static no.nav.ezbrev.utils.TestEzBrevDataUtil.BREVDATA_ID;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@AutoConfigureMockMvc
public class GodkjennControllerTest {


	@MockBean
	private GodkjennService godkjennServiceMock;

	@MockBean
	private HentDokumentConsumer hentDokumentConsumerMock;

	@Mock
	private BrevdataRepository mockedBrevdataRepository;

	@Autowired
	private MockMvc mockMvc;


	@BeforeEach
	public void setUp() throws EzbrevFunctionalException, EzbrevTechnicalException {

		when(mockedBrevdataRepository.findBrevdataByBrevdataId(BREVDATA_ID).get()).thenReturn(Brevdata.builder().build());



	}

	@Test
	@DisplayName("Get /brevdata/hentLastGodkjent/{brevdataId} ")
	public void shouldReturn(){


		GodkjennResponse mockGodkjennResponse = GodkjennResponse.builder().message("").build();


	}

}
