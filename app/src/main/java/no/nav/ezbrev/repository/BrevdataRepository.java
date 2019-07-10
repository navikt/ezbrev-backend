package no.nav.ezbrev.repository;


import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Dokumentmal;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface BrevdataRepository extends CrudRepository<Brevdata, Long> {

	Optional<Brevdata> findBrevdataByBrevdataId(Long brevdataId);

	Brevdata findBrevdataByBeskrivelse(String beskrivelse);

	List<Brevdata> findAllByDokumentmal(Dokumentmal dokumentmal);

	void deleteBrevdataByBrevdataId(Long brevdataId);

	@Query(value = "select b.DOKUMENTMAL_ID from BREVDATA b where b.BREVDATA_ID = :brevdataId", nativeQuery = true)
	Long findDokumentmalIdByBrevdataId(@Param("brevdataId") Long brevdataId);


	@Query(value = "select distinct b.BREVDATA_ID from BREVDATA b where b.DOKUMENTMAL_ID = :dokumentmalID", nativeQuery = true)
	List<BigDecimal> findDokumentmal(@Param("dokumentmalID") Long dokumentmalID);

	@Query(value = "select distinct b.BREVDATA_ID from BREVDATA b where b.DOKUMENTMAL_ID = :dokumentmalID", nativeQuery = true)
	List<BigDecimal> getIDByDokumentmalID(@Param("dokumentmalID") Long dokumentmalID);

	@Query(value = "select distinct b.LEVERANSE from Brevpakke b where b.NAVN = :pakke", nativeQuery = true)
	List<String> getLeveranser(@Param("pakke") String pakke);

	@Query(value = "select b.BREVPAKKE_VERSJON from Brevpakke b where b.LEVERANSE = :leveranse and b.NAVN = :pakke", nativeQuery = true)
	List<String> getVersjoner(@Param("pakke") String pakke, @Param("leveranse") String leveranse);

	@Query(value = "select dm.DOKUMENTTYPE_ID from DOKUMENTMAL dm " + "where dm.BREVPAKKE_ID = " +
			"(select b.BREVPAKKE_ID from Brevpakke b " + "where b.NAVN = :pakke and b.LEVERANSE = :leveranse and b.BREVPAKKE_VERSJON = :brevpakkeVerson)",
			nativeQuery = true)
	List<String> getMaler(@Param("pakke") String pakke, @Param("leveranse") String leveranse, @Param("brevpakkeVerson") String brevpakkeVerson);
}
