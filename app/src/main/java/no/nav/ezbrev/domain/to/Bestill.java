package no.nav.ezbrev.domain.to;

import com.google.common.base.Objects;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Bestill {

	private String brevmal;
	private String xml;

	private boolean rediger;

	private boolean utledRegisterInfo;

	private String journalpostId;


	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (!(o instanceof Bestill)) return false;
		Bestill bestill = (Bestill) o;
		return Objects.equal(rediger, bestill.rediger) &&
				Objects.equal(brevmal, bestill.brevmal) &&
				Objects.equal(xml, bestill.xml) &&
				Objects.equal(journalpostId, bestill.journalpostId);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(brevmal, xml, rediger, journalpostId);
	}
}
