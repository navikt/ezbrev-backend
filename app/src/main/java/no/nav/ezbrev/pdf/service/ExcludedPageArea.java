package no.nav.ezbrev.pdf.service;

import lombok.Builder;
import lombok.Data;
import org.apache.pdfbox.util.Matrix;

@Data
@Builder
public class ExcludedPageArea {

	final int page;
	private final int x1;
	private final int y1;
	private final int x2;
	private final int y2;
}
