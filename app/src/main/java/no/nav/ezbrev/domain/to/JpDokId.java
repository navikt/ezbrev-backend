package no.nav.ezbrev.domain.to;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class JpDokId {
    String jpId;
    String dokId;
    String metawriteUrl;
}