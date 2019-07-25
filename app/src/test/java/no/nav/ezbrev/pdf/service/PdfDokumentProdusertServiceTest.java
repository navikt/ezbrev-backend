package no.nav.ezbrev.pdf.service;

import no.nav.ezbrev.domain.objects.Brevdata;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;


import javax.inject.Inject;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import static no.nav.ezbrev.utils.TestUtils.classpathToByte;


public class PdfDokumentProdusertServiceTest {

	@Inject
	private PdfDokumentProdusertService pdfDokumentProdusertService;




	@Test
	public void shouldProduceDokumentFrom() throws IOException {
		Brevdata brevdata = Brevdata.builder().build();

		File produced = File.createTempFile("actual","pdf",null);
		FileOutputStream fileOutputStream = new FileOutputStream(produced);

	}

	@Test
	public void shouldFikkDifferenceMellomToBrev() throws IOException {

		byte[] expectedDokument =  classpathToByte("test_document.pdf");




	}

}