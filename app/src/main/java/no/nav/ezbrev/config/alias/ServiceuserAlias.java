package no.nav.ezbrev.config.alias;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@ToString
@Builder
@ConfigurationProperties("serviceuser")
@AllArgsConstructor
@NoArgsConstructor
@Validated
public class ServiceuserAlias {

    @NotBlank
    private String username;
    @NotBlank
    private String password;

}
