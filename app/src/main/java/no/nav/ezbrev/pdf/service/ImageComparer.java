package no.nav.ezbrev.pdf.service;


import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j

public class ImageComparer {

	private final PdfDokumentProdusertService pdfDokumentProdusertService;

	public ImageComparer(PdfDokumentProdusertService pdfDokumentProdusertService) {
		this.pdfDokumentProdusertService = pdfDokumentProdusertService;
	}

	/*public static void main(String[] args) {

		System.out.println(System.getProperty("user.dir"));



		// Java 7
		System.out.println(Paths.get("").toAbsolutePath().toString());

	}
	public void compareImage(byte[] originalImage, byte[] expectedImage) throws IOException {


		List<byte[]> originalImageList = pdfDokumentProdusertService.konverterPdfToImage(originalImage);
		List<byte[]> expectedImageList = pdfDokumentProdusertService.konverterPdfToImage(expectedImage);


		File tempDir = Files.createTempDir();
		Path path = tempDir.toPath();
		File actulaPdfFile = File.createTempFile("actual", ".png");
		FileOutputStream fileOutputStreamActual = new FileOutputStream(actulaPdfFile);
		fileOutputStreamActual.write(originalImage);

		File expectedPdfFile = File.createTempFile("expected", ".png", null);
		FileOutputStream fileOutputStreamExpected = new FileOutputStream(expectedPdfFile);
		fileOutputStreamExpected.write(expectedImage);


	}*/
}

