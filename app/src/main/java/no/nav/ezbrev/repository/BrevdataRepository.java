package no.nav.ezbrev.repository;


import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Dokumentmal;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BrevdataRepository extends CrudRepository<Brevdata, Long> {

	Optional<Brevdata> findBrevdataByBrevdataId(Long brevdataId);

	Brevdata findBrevdataByBeskrivelse(String beskrivelse);

	List<Brevdata> findAllByDokumentmal(Dokumentmal dokumentmal);

	void deleteBrevdataByBrevdataId(Long brevdataId);
}