package no.nav.ezbrev.pdf.service;

import org.apache.commons.io.IOUtils;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class TestUtils {


	public static String classpathToString(String path) throws IOException {
		return IOUtils.toString(new ClassPathResource(path).getInputStream(), StandardCharsets.UTF_8);
	}

	public static byte[] classpathToByte(String path) throws IOException {
		return IOUtils.toByteArray(new ClassPathResource(path).getInputStream());
	}


}
