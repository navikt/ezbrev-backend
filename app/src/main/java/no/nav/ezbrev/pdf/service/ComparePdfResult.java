package no.nav.ezbrev.pdf.service;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ComparePdfResult {
	List<byte[]> pngDiffImages;
	Integer pdfErrorCount;
}
