package no.nav.ezbrev.domain.to;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DokkatTo {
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
    }
}
