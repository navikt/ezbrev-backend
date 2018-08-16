package no.nav.ezbrev.pdf.converter;

import com.google.common.collect.Lists;
import no.nav.ezbrev.util.ShellUtils;
import org.apache.commons.exec.OS;
import org.springframework.stereotype.Service;

import javax.inject.Inject;
import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;

import static com.google.common.collect.Iterables.toArray;

/**
 * Wrapper for GhostScript
 *
 * @author Andreas Berg Skomedal, Visma Consulting.
 */
@Service
public class GhostScript implements  Pdf2PngConverter {

	private static final int TIMEOUT = 60_000;
	public static final String BIN;

	@Inject
	private ShellUtils shell;

	static {
		if (OS.isFamilyWindows()) {
			BIN = "gswin64c";
		} else {
			BIN = "gs";
		}
	}

	/**
	 * Convert pdf to jpg multiple
	 */
	@Override
	public List<byte[]> pdfToPng(byte[] input, int dpi, Integer startPage, Integer endPage) {
		List<byte[]> result = new ArrayList<>();
		for (int i = startPage; i <= endPage; i++) {
			result.add(pdfToPng(input, dpi, i));
		}

		return result;
	}

	/**
	 * Convert single pdf page to png
	 */
	@Override
	public byte[] pdfToPng(byte[] input, int dpi, Integer page) {
		List<String> args = Lists.newArrayList();
		// first page inclusive
		args.add("-dFirstPage=" + page);
		// last page inclusive
		args.add("-dLastPage=" + page);
		// disable user interaction between pages converted
		args.add("-dNOPAUSE");
		//Transparent background
		args.add("-dBackground transparent");
		// disable user interaction at end of processing
		args.add("-dBATCH");
		// restrict file access to those given as parameters and ghostscript libraries
		args.add("-dSAFER");
		//  convert to JPEG
		args.add("-sDEVICE=png16m");
		// disable ghostscript verbose
		args.add("-q");
		// DPI of output
		args.add("-r" + dpi);
		// write stdout
		args.add("-sOutputFile=%stdout%");
		// read stdin
		args.add("-_");

		return shell.runcommand(BIN, toArray(args, String.class), new ByteArrayInputStream(input), TIMEOUT);
	}

}
