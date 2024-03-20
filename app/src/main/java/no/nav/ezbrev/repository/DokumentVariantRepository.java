package no.nav.ezbrev.repository;

import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Dokumentvariant;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

public interface DokumentVariantRepository extends CrudRepository<Dokumentvariant, Long> {

    Dokumentvariant findDokumentvariantByBrevdata(Brevdata brevdata);

    @Query(value = "select distinct d.DOKUMENTMAL_ID from DOKUMENTVARIANT d where BREVDATA_ID=:brevdataId", nativeQuery = true)
    Long findDokumentIdByBrevdataId(@Param("brevdataId") Long brevdataId);
}
