package no.nav.ezbrev.pdf.service;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.exception.EzbrevFunctionalIoException;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImage;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.stereotype.Component;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import static org.apache.commons.lang3.BooleanUtils.isFalse;

@Component
@Slf4j
public class PDFDokumentProduserService {


	private void produserPdfBrevDokument(){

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
		kovertertDokument.close();

		return dokumentByteStream.toByteArray();
	}


	public PDDocument pdDocument(byte[] dokumentInput) throws IOException 	{

		try(PDDocument document = PDDocument.load(dokumentInput)) {

			return document;

		} catch (EzbrevFunctionalIoException  e){

			log.info(String.format("Fant ingen godkjent pdf dokument, feilmelding={}",e.getMessage()));
			throw new EzbrevFunctionalIoException(String.format("Fant ingen godkjent pdf dokument, feilmelding={}",e.getMessage()),e.getHttpStatus());


		}
	}

}
