package no.nav.ezbrev.config.alias;


import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.NotEmpty;

@Setter
@Getter
@ToString
@ConfigurationProperties("fasitezbrev")
@Validated
public class FasitProperties {

    @NotEmpty
    private String username;
    @NotEmpty
    private String password;
}
