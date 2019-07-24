package no.nav.ezbrev.pdf.service;

import no.nav.ezbrev.consumer.HentDokumentConsumer;
import no.nav.ezbrev.domain.objects.Mask;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.MaskRepository;
import no.nav.ezbrev.utils.TestEzBrevDataUtil;
import org.junit.jupiter.api.BeforeAll;
import org.mockito.Mock;

import javax.inject.Inject;
import java.util.HashSet;
import java.util.Optional;

import static no.nav.ezbrev.utils.TestEzBrevDataUtil.BREVDATA_ID;
import static org.mockito.Mockito.when;

class SammenlignServiceTest {


	@Inject
	private HentDokumentConsumer hentDokumentConsumer;

	@Mock
	private BrevdataRepository brevdataRepository;

	@Mock
	private MaskRepository maskRepository;

	@Inject
	private PdfDokumentProdusertService pdfDokumentProdusertService;

	@Inject
	private PdfService pdfService;

	@BeforeAll
	public void setUp(){

		when(brevdataRepository.findBrevdataByBrevdataId(BREVDATA_ID)).thenReturn(Optional.of(TestEzBrevDataUtil.createBrevData()));
		when(maskRepository.findAllByDokumentmal(TestEzBrevDataUtil.createBrevData().getDokumentmal())).thenReturn(new HashSet<Mask>());
	}

}