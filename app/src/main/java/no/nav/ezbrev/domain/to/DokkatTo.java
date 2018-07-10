package no.nav.ezbrev.domain.to;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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

    public void setInfoFrontend(){
        infoFrontend = InfoFrontend.builder().build();
        infoFrontend.setMalID(this.dokumenttypeId);
        infoFrontend.setDokumentTittel(this.dokumentTittel);
        infoFrontend.setRedigerbar(this.dokumentProduksjonsInfo.isRedigerbar());
        infoFrontend.setRedigerbarMalId(this.dokumentProduksjonsInfo.getRedigerbarMalId());
        infoFrontend.setHasVedlegg(this.dokumentProduksjonsInfo.isVedlegg());
        infoFrontend.setBrevPakke(this.dokumentProduksjonsInfo.getMalLogikkFil());
        infoFrontend.setBrevpakkenavn(getLeadingPart(this.dokumentProduksjonsInfo.getMalXsdReferanse()));
    }

    private String getLeadingPart(String text) {
        if(!text.contains("/"))
            return text;
        return text.substring(0, text.indexOf('/') > -1 ? text.indexOf('/') : 0);
    }

}
