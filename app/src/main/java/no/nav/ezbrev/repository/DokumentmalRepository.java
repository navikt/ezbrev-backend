package no.nav.ezbrev.repository;

import no.nav.ezbrev.domain.objects.Brevpakke;
import no.nav.ezbrev.domain.objects.Dokumentmal;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DokumentmalRepository extends CrudRepository<Dokumentmal, Long> {

	Dokumentmal findFirstDokumentmalByDokumenttypeIdAndBrevpakke(String dokumenttypeId, Brevpakke brevpakke);

	Dokumentmal findDokumentmalByDokumentmalId(Long dokumentmalId);

	@Query(value = "select d.DOKUMENTMAL_ID from DOKUMENTMAL d where d.DOKUMENTTYPE_ID = :dokumenttypeID", nativeQuery = true)
	List<Long> findDokumentmalIdBydokumenttypeId(@Param("dokumenttypeID") String dokumenttypeID);

	@Query(value = "select n.DOKUMENTMAL_ID from DOKUMENTMAL n where n.OPPRETTET_DATO = (select max(d.OPPRETTET_DATO) from DOKUMENTMAL d where d.DOKUMENTTYPE_ID LIKE :dokumenttypeID)", nativeQuery = true)
	Long findOpprettetDatoBydokumenttypeId(@Param("dokumenttypeID") String dokumenttypeID);
}