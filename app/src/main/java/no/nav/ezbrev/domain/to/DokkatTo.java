package no.nav.ezbrev.domain.to;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jdk.nashorn.internal.objects.annotations.Getter;
import jdk.nashorn.internal.objects.annotations.Setter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.client.RestTemplate;

import javax.inject.Inject;
import java.util.Arrays;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DokkatTo {

    @Inject
    private RestTemplate restTemplate;

    private DokumentProduksjonsInfo dokumentProduksjonsInfo;
    private String dokumenttypeId;
    private String dokumentTittel;
    private InfoFrontend infoFrontend;




}
