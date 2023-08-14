package no.nav.ezbrev.repository;

import no.nav.ezbrev.domain.objects.Dokumentmal;
import no.nav.ezbrev.domain.objects.Mask;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;
import java.util.Set;

public interface MaskRepository extends CrudRepository<Mask,Long> {
    Set<Mask> findAllByDokumentmal(Dokumentmal dokumentmal);

    void deleteMaskByMaskId(Long maskId);

    void deleteMasksByDokumentmal(Dokumentmal dokumentmal);

    @Override
    Mask save(Mask mask);

    Optional<Mask> findMaskByMaskId(Long maskId);
}
