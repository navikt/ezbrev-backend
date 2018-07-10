package no.nav.ezbrev.repository;

import no.nav.ezbrev.domain.objects.Brevpakke;
import no.nav.ezbrev.domain.objects.Dokumentmal;
import no.nav.ezbrev.sql.to.XmlResult;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.ArrayList;
import java.util.List;

public interface DokumentmalRepository extends CrudRepository<Dokumentmal, Long> {
    Dokumentmal findDokumentmalByDokumenttypeIdAndBrevpakke(String dokumenttypeId, Brevpakke brevpakke);

    List<Dokumentmal> findAllByBrevpakke(Brevpakke brevpakke);

    Dokumentmal findDokumentmalByDokumentmalId(Long dokumentmalId);


}
