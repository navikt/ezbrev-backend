package no.nav.ezbrev.sql.support;


import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.consumer.multienv.Environment;
import no.nav.ezbrev.consumer.multienv.MultiEnvironmentServiceLookup;
import no.nav.ezbrev.sql.BestillingXmlService;
import no.nav.ezbrev.sql.to.XmlResult;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;

import static no.nav.ezbrev.consumer.multienv.MultiEnvironmentServiceLookup.Datasources.JOARK;

@Service
@Slf4j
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


	public JoarkSqlService(MultiEnvironmentServiceLookup multiEnvironmentServiceLookup) {
		super(multiEnvironmentServiceLookup);
	}

	@Override
	public XmlResult getXmlForJpId(Long jpid, Environment env) {
		List<Map<String, Object>> maps = getJdbcTemplate(env).queryForList(BASE_QUERY + " AND j.JOURNALPOST_ID = ?", jpid);
		return mapToXmlResult(maps);
	}

	@Override
	public XmlResult getXmlForDokId(Long dokid, Environment env) {
		List<Map<String, Object>> maps = getJdbcTemplate(env).queryForList(BASE_QUERY + " AND di.DOKUMENT_INFO_ID = ?", dokid);
		return mapToXmlResult(maps);
	}

	@Override
	public XmlResult getXmlForMottakerId(String mottakerId, Environment env) {
		JdbcTemplate jdbcTemplate = getJdbcTemplate(env);
		List<Map<String, Object>> maps = jdbcTemplate.queryForList(BASE_QUERY + " AND b.BRUKER_ID = ?" +
				" AND di.DATO_OPPRETTET >= sysdate - 14", mottakerId);
		return mapToXmlResult(maps);
	}

	@Override
	public void ping(Environment env) {
		getJdbcTemplate(env).queryForObject("SELECT COUNT(1) FROM T_BATCH_JOB_INSTANCE", BigInteger.class);
	}

	@Override
	protected MultiEnvironmentServiceLookup.Datasources dataSourceName() {
		return JOARK;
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
