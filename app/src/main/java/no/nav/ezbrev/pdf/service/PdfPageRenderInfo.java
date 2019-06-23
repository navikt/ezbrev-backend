package no.nav.ezbrev.pdf.service;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;


@Getter
@Setter
public class PdfPageRenderInfo {

	List<Integer> removePage= new ArrayList<>();
	List<Integer> konverterPdfToBilde = new ArrayList<>();
}
