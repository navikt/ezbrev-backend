package no.nav.ezbrev.pdf.converter;


import java.util.List;

/**
 * Interface for conversion of PDF to JPG
 *
 * @author Andreas Skomedal, Visma Consulting.
 */
public interface Pdf2PngConverter {
	List<byte[]> pdfToPng(byte[] input, int dpi, Integer startPage, Integer endPage);

	byte[] pdfToPng(byte[] input, int dpi, Integer page);
}
