package no.nav.ezbrev.pdf.service;

import de.redsix.pdfcompare.PdfComparator;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.consumer.HentDokumentConsumer;
import no.nav.ezbrev.domain.to.GodkjentPdf;
import no.nav.ezbrev.domain.to.SammenlignReply;
import no.nav.ezbrev.exception.EzbrevFunctionalIoException;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDMetadata;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.xmpbox.XMPMetadata;
import org.apache.xmpbox.schema.DublinCoreSchema;
import org.apache.xmpbox.schema.PDFAIdentificationSchema;
import org.apache.xmpbox.type.BadFieldValueException;
import org.apache.xmpbox.xml.XmpSerializer;
import org.springframework.stereotype.Component;

import javax.xml.transform.TransformerException;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

@Component
@Slf4j
public class PdfDokumentProdusertService {

	private final HentDokumentConsumer hentDokumentConsumer;

	public PdfDokumentProdusertService(HentDokumentConsumer hentDokumentConsumer) {
		this.hentDokumentConsumer = hentDokumentConsumer;
	}

	public byte[] konverterPdfDokumentToImage(byte[] pdfDokumentInput) throws IOException {
		PDDocument originalDocument = pdDocument(pdfDokumentInput);
		PDFRenderer pdfRenderer = new PDFRenderer(originalDocument);
		PDDocument kovertertDokument = new PDDocument();

			for (int sideTall = 0; sideTall < originalDocument.getNumberOfPages(); sideTall++) {

				Double renderScale = 4D;
				Double sideScale = 1 / renderScale;
				BufferedImage bufferedImage = pdfRenderer.renderImageWithDPI(sideTall, renderScale.floatValue());
				PDImageXObject pdImageXObject = LosslessFactory.createFromImage(originalDocument, bufferedImage);
				Double heightScaled = pdImageXObject.getHeight() * sideScale;
				Double widthScaled = pdImageXObject.getWidth() * sideScale;

				PDPage originalPage = originalDocument.getPage(sideTall);
				originalPage.getCOSObject().removeItem(COSName.CONTENTS);
				kovertertDokument.addPage(originalPage);

				try (PDPageContentStream contentStream = new PDPageContentStream(kovertertDokument, originalPage, PDPageContentStream.AppendMode.OVERWRITE, false, false)) {
					contentStream.drawImage(pdImageXObject, originalPage.getMediaBox().getLowerLeftX(), originalPage.getMediaBox().getLowerLeftY(), widthScaled.floatValue(), heightScaled.floatValue());
				}

			}


			ByteArrayOutputStream dokumentByteStream = new ByteArrayOutputStream();
			kovertertDokument.save(dokumentByteStream);
			originalDocument.close();
			kovertertDokument.close();


		return dokumentByteStream.toByteArray();
	}



	public PDDocument pdDocument(byte[] dokumentInput) throws IOException {

		try (PDDocument document = PDDocument.load(dokumentInput)) {
			return document;
		} catch (EzbrevFunctionalIoException e) {
			log.info(String.format("Fant ingen godkjent pdf dokument, feilmelding=%s", e.getMessage()));
			throw new EzbrevFunctionalIoException(String.format("Fant ingen godkjent pdf dokument, feilmelding=%s og HttpStatus:%s", e.getMessage()), e.getHttpStatus());
		}
	}



	private void addXMPDataToPdf(PDDocument pdDocumentBilde) throws IOException{

		XMPMetadata xmp = XMPMetadata.createXMPMetadata();

		try{
			DublinCoreSchema dublinCoreSchema =xmp.createAndAddDublinCoreSchema();
			dublinCoreSchema.setTitle("ezbrev");

			PDFAIdentificationSchema identificationSchema = xmp.createAndAddPFAIdentificationSchema();
			identificationSchema.setPart(1);
			identificationSchema.setConformance("B");

			XmpSerializer serializer = new XmpSerializer();
			ByteArrayOutputStream byteArrayOutputStream=new ByteArrayOutputStream();
			serializer.serialize(xmp,byteArrayOutputStream,true);

			PDMetadata pdMetadata = new PDMetadata(pdDocumentBilde);
			pdMetadata.importXMPMetadata(byteArrayOutputStream.toByteArray());
			pdDocumentBilde.getDocumentCatalog().setMetadata(pdMetadata);

		} catch (BadFieldValueException | TransformerException e){
			throw  new IllegalArgumentException(e);
		}
	}


	private byte[] comparePdf(byte[] expectedPdfDokument,byte[] actualPdfDokument) throws IOException {

		ByteArrayOutputStream byteArrayBrevOutPut = new ByteArrayOutputStream();

		try {
			File actulaPdfFile = File.createTempFile("actual", ".pdf", null);
			FileOutputStream fileOutputStreamActual = new FileOutputStream(actulaPdfFile);
			fileOutputStreamActual.write(actualPdfDokument);

			File expectedPdfFile = File.createTempFile("expected", ".pdf", null);
			FileOutputStream fileOutputStreamExpected = new FileOutputStream(expectedPdfFile);
			fileOutputStreamExpected.write(expectedPdfDokument);
			PdfComparator pdfComparatorResult = new PdfComparator("expected.pdf", "actual.pdf");
			pdfComparatorResult.getResult().writeTo(byteArrayBrevOutPut);
			return byteArrayBrevOutPut.toByteArray();

		} catch (EzbrevFunctionalIoException e){
			log.warn(String.format("Fant ikke aktual dokument  med feilmelding=%s",e.getMessage()));
			throw  new EzbrevFunctionalIoException(String.format("Fant ikke dokument med feilmelding=%s",e.getMessage()),e);
		}

	}



}
