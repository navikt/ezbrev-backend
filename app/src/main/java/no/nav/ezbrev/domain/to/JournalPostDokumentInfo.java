package no.nav.ezbrev.domain.to;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Builder
@Getter
@Setter
public class JournalPostDokumentInfo {
    String journalpostId;
    String dokumentId;
    String metawriteUrl;
}