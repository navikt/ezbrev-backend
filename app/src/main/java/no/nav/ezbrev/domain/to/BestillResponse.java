package no.nav.ezbrev.domain.to;

import lombok.Builder;
import lombok.Data;


@Data
@Builder
public class BestillResponse {
	private String journalpostId;
	private String dokumentInfoId;

	private String mimetype;
	private String metawriteUri;
	private byte[] document;
}
