package no.nav.ezbrev.domain.auxillary;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import lombok.Getter;

import java.io.Serializable;

@MappedSuperclass
@SuppressWarnings("serial")
@Getter
public abstract class AbstractDomainObject implements Serializable {

	@Embedded
	private ChangeStamp changeStamp;

	@JsonIgnore
	@Version
	@Column(name = "versjon", nullable = false)
	private long version;
}
