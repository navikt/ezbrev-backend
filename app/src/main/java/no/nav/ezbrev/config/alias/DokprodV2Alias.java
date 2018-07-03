package no.nav.ezbrev.config.alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.validator.constraints.NotEmpty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.Min;

/**
 * @author Ugur Alpay Cenar, Visma Consulting.
 */
@Getter
@Setter
@ToString
@ConfigurationProperties("dokumentproduksjon-v2")
@Validated
public class DokprodV2Alias {
	@NotEmpty
	private String endpointurl;
	private String description;
	@Min(1)
	private int readtimeoutms;
	@Min(1)
	private int connecttimeoutms;
}

