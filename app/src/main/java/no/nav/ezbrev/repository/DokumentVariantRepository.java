package no.nav.ezbrev.repository;

import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Dokumentvariant;
import org.springframework.data.repository.CrudRepository;

public interface DokumentVariantRepository extends CrudRepository<Dokumentvariant, Long> {

    Dokumentvariant findDokumentvariantByBrevdata(Brevdata brevdata);
}
