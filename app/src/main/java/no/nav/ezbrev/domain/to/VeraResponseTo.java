package no.nav.ezbrev.domain.to;

import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VeraResponseTo{
    private List<AppInfo> appInfoList;
}
