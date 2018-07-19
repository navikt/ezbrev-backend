package no.nav.ezbrev.domain.to;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppInfo {
    private String environment;

    @Override
    public String toString() {
        return environment;
    }
}
