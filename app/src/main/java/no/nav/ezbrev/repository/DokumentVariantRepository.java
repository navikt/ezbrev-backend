package no.nav.ezbrev.repository;

import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Dokumentmal;
import no.nav.ezbrev.domain.objects.Dokumentvariant;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DokumentVariantRepository extends CrudRepository<Dokumentvariant, Long> {
    Dokumentvariant findDokumentvariantByBrevdata(Brevdata brevdata);

    Dokumentvariant findAllByDokumentvariantId(Long dokumentvariantId);

    Dokumentmal findDokumentmalByBrevdata(Brevdata brevdata);

    List<Dokumentvariant> findAllByDokumentmal(Dokumentmal dokumentmal);

    @Query(value = "select distinct d.DOKUMENTMAL_ID from T4_EZBREV.DOKUMENTVARIANT d where BREVDATA_ID=:brevdataId", nativeQuery = true)
    Long findDokumentIdByBrevdataId(@Param("brevdataId") Long brevdataId);

}
