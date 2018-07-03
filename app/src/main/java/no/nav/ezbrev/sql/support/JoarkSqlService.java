package no.nav.ezbrev.sql.support;


import no.nav.ezbrev.sql.BestillingXmlService;
import no.nav.ezbrev.sql.to.XmlResult;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;

/**
 * Sql Service aimed at Joark
 *
 * @author Andreas Skomedal, Visma Consulting.
 */
@Service
public class JoarkSqlService extends AbstractEnvIndependentSqlService implements BestillingXmlService {

	private static final String BASE_QUERY = "SELECT " +
			"j.JOURNALPOST_ID, " +
			"di.DOKUMENT_INFO_ID, " +
			"di.BREV_KODE, " +
			"b.BRUKER_ID, " +
			"df.fil, " +
			"df.DATO_OPPRETTET " +
			"FROM T_JOURNALPOST j " +
			"LEFT JOIN T_JP_DOK_INFO_REL r ON j.JOURNALPOST_ID = r.JOURNALPOST_ID " +
			"LEFT JOIN T_BRUKER b ON j.JOURNALPOST_ID = b.JOURNALPOST_ID " +
			"LEFT JOIN T_DOKUMENT_INFO di ON di.DOKUMENT_INFO_ID = r.DOKUMENT_INFO_ID " +
			"LEFT JOIN T_FIL_DETALJER f ON di.DOKUMENT_INFO_ID = f.DOKUMENT_INFO_ID " +
			//"LEFT JOIN T_SAKSRELASJON s ON s.journalpost_id = j.journalpost_id " +
			"INNER JOIN T_DOKUMENT_FIL df ON f.FIL_UUID = df.FIL_UUID " +
			"WHERE f.k_variant_format = 'BREVBESTILLING' ";

	@Override
	public XmlResult getXmlForJpId(Long jpid, String env) {
		List<Map<String, Object>> maps = getJdbcTemplate(env).queryForList(BASE_QUERY + " AND j.JOURNALPOST_ID = ?", jpid);
		return mapToXmlResult(maps);
	}

	@Override
	public XmlResult getXmlForDokId(Long dokid, String env) {
		List<Map<String, Object>> maps = getJdbcTemplate(env).queryForList(BASE_QUERY + " AND di.DOKUMENT_INFO_ID = ?", dokid);
		return mapToXmlResult(maps);
	}

	@Override
	public XmlResult getXmlForMottakerId(String mottakerId, String env) {
		JdbcTemplate jdbcTemplate = getJdbcTemplate(env);
		List<Map<String, Object>> maps = jdbcTemplate.queryForList(BASE_QUERY + " AND b.BRUKER_ID = ?" +
				" AND di.DATO_OPPRETTET >= sysdate - 14", mottakerId);
		return mapToXmlResult(maps);
	}

	@Override
	public void ping(String env) {
		getJdbcTemplate(env).queryForObject("SELECT COUNT(1) FROM T_BATCH_JOB_INSTANCE", BigInteger.class);
	}

//	public HentDokumentTo hentArkivDokument(String env, Long dokumentInfoId) {
//		JdbcTemplate jdbcTemplate = getJdbcTemplate(env);
//		String dokumentStatus = jdbcTemplate.queryForObject(
//				"select k_dokument_s " +
//						"FROM T_DOKUMENT_INFO " +
//						"WHERE DOKUMENT_INFO_ID = ?", String.class, dokumentInfoId);
//
//		byte[] fil = null;
//		if ("FERDIGSTILT".equals(dokumentStatus)) {
//			try {
//				fil = jdbcTemplate.queryForObject(
//						"select fil " +
//								"FROM T_DOKUMENT_INFO di " +
//								"LEFT JOIN T_FIL_DETALJER f ON di.DOKUMENT_INFO_ID = f.DOKUMENT_INFO_ID " +
//								"LEFT JOIN T_DOKUMENT_FIL df ON f.FIL_UUID = df.FIL_UUID " +
//								"WHERE f.k_variant_format = 'ARKIV' " +
//								"AND di.DOKUMENT_INFO_ID = ?", byte[].class, dokumentInfoId);
//			} catch (IncorrectResultSizeDataAccessException e) {
//				// not loaded blob data in a test env
//				dokumentStatus = "FIL_IKKE_FUNNET";
//			}
//		}
//		return new HentDokumentTo(dokumentStatus, fil);
//	}

	@Override
	protected String applicationName() {
		return "joark";
	}

	@Override
	protected String dataSourceName() {
		return "JoarkDS";
	}

	@Override
	protected String mottakerColumn() {
		return "BRUKER_ID";
	}

	@Override
	protected String datoOpprettetColumn() {
		return "DATO_OPPRETTET";
	}

	@Override
	protected String brevmalColumn() {
		return "BREV_KODE";
	}

	@Override
	protected String xmlColumn() {
		return "FIL";
	}

}
