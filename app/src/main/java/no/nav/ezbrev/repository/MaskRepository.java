package no.nav.ezbrev.repository;

import no.nav.ezbrev.domain.objects.Dokumentmal;
import no.nav.ezbrev.domain.objects.Mask;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Set;

public interface MaskRepository extends CrudRepository<Mask,Long> {
    //Mask findMaskByDokumentmal(Dokumentmal dokumentmal);
    Set<Mask> findAllByDokumentmal(Dokumentmal dokumentmal);

    void deleteMaskByMaskId(Long maskId);

    void deleteMasksByDokumentmal(Dokumentmal dokumentmal);



    Mask save(Mask mask);

    Mask findMaskByMaskId(Long maskId);
}
