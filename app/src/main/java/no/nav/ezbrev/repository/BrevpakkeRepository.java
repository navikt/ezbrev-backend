package no.nav.ezbrev.repository;

import no.nav.ezbrev.domain.objects.Brevpakke;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface BrevpakkeRepository extends CrudRepository<Brevpakke, Long> {
	Brevpakke findBrevpakkeByNavn(String navn);

	Brevpakke findBrevpakkeByBrevpakkeId(Long id);

	@Override
	List<Brevpakke> findAll();

	void deleteBrevpakkeByBrevpakkeId(Long brevpakkeId);

	List<Brevpakke> findAllByNavn(String navn);

	@Query(value = "select * FROM BREVPAKKE", nativeQuery = true)
	List<Brevpakke> getAll();
}
