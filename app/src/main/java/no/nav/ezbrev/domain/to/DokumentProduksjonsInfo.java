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
public class DokumentProduksjonsInfo {
    private String malLogikkFil;
    private boolean vedlegg;
    private String redigerbarMalId;
    private String malXsdReferanse;

    public boolean isRedigerbar(){
        return redigerbarMalId!=null;
    }
}
