package no.nav.ezbrev.domain.auxillary;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
public class RestRef {

	@JsonProperty("$ref")
	private String ref;

	public RestRef(String ref) {
		this.ref = ref;
	}

	public String getRef() {
		return ref;
	}
}
