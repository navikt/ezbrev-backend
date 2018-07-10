package no.nav.ezbrev.repository;

import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Dokumentvariant;
import no.nav.ezbrev.domain.objects.FilInfo;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface FilinfoRepository extends CrudRepository<FilInfo, Long> {
    List<FilInfo> findAllByDokumentvariant(Dokumentvariant dokumentvariant);

    FilInfo findByFilInfoId(Long filinfoId);

    void deleteAllByDokumentvariant(Dokumentvariant dokumentvariant);
}
