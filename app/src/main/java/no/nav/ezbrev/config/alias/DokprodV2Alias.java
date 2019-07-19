package no.nav.ezbrev.config.alias;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;

/**
 * @author Ugur Alpay Cenar, Visma Consulting.
 */
@Getter
@Setter
@Builder
@ToString
@ConfigurationProperties("dokumentproduksjonv2")
@Validated
public class DokprodV2Alias {
	@NotEmpty
	private String url;
	private String description;
	@Min(1)
	private int readtimeoutms;
	@Min(1)
	private int connecttimeoutms;
}

