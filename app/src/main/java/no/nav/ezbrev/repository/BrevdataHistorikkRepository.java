package no.nav.ezbrev.repository;


import no.nav.ezbrev.domain.objects.BrevdataHistorikk;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BrevdataHistorikkRepository extends CrudRepository<BrevdataHistorikk, Long> {

}
