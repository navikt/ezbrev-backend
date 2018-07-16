package no.nav.ezbrev.repository;

import no.nav.ezbrev.domain.objects.Brevpakke;
import no.nav.ezbrev.domain.objects.Dokumentmal;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface BrevpakkeRepository extends CrudRepository<Brevpakke, Long> {
    Brevpakke findBrevpakkeByNavnAndLeveranseAndBrevpakkeVersjon(String navn, String leveranse, String brevpakkeVersjon);

    List<Brevpakke> findAllByNavnAndLeveranse(String navn, String leveranse);

    Brevpakke findBrevpakkeByBrevpakkeId(Long id);

    List<Brevpakke> findAll();

    void deleteBrevpakkeByBrevpakkeId(Long brevpakkeId);

    List<Brevpakke> findAllByNavn(String navn);

    @Query(value = "select distinct b.leveranse from Brevpakke b", nativeQuery = true)
    List<String> getDistinctLeveranser();

    @Query(value = "select * FROM BREVPAKKE", nativeQuery = true)
    List<Brevpakke> getAll();
}
