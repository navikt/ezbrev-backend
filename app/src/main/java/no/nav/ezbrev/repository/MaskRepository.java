package no.nav.ezbrev.repository;

import no.nav.ezbrev.domain.objects.Dokumentmal;
import no.nav.ezbrev.domain.objects.Mask;
import org.springframework.data.repository.CrudRepository;

import java.util.Set;

public interface MaskRepository extends CrudRepository<Mask,Long> {
    //Mask findMaskByDokumentmal(Dokumentmal dokumentmal);
    Set<Mask> findAllByDokumentmal(Dokumentmal dokumentmal);
}
