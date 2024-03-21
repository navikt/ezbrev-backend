package no.nav.ezbrev.repository;

import no.nav.ezbrev.domain.objects.Brevpakke;
import no.nav.ezbrev.domain.objects.Dokumentmal;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DokumentmalRepository extends CrudRepository<Dokumentmal, Long> {

	Dokumentmal findFirstDokumentmalByDokumenttypeIdAndBrevpakke(String dokumenttypeId, Brevpakke brevpakke);
}