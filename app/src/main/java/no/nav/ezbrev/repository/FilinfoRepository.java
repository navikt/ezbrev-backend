package no.nav.ezbrev.repository;

import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Dokumentvariant;
import no.nav.ezbrev.domain.objects.FilInfo;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.sql.Timestamp;
import java.util.List;

public interface FilinfoRepository extends CrudRepository<FilInfo, Long> {
    List<FilInfo> findAllByDokumentvariant(Dokumentvariant dokumentvariant);

    FilInfo findByFilInfoId(Long filinfoId);

    void deleteByFilInfoId(Long filinfoId);

    void deleteAllByDokumentvariant(Dokumentvariant dokumentvariant);

    @Query(value = "select f.OPPRETTET_AV from FIL_INFO f where f.FIL_INFO_ID=:filInfoId", nativeQuery = true)
    String findOpprettetAv(@Param("filInfoId") Long filInfoId);

    @Query(value = "select f.OPPRETTET_DATO from FIL_INFO f where f.FIL_INFO_ID=:filInfoId", nativeQuery = true)
    Timestamp findOpprettetDato(@Param("filInfoId") Long filInfoId);
}
