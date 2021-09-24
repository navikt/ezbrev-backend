package no.nav.ezbrev.sql.support;


import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.consumer.fasit.FasitConsumer;
import no.nav.ezbrev.sql.BestillingXmlService;
import no.nav.ezbrev.sql.to.XmlResult;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;

/**
 * Sql service aimed at Dokprod
 *
 * @author Andreas Skomedal, Visma Consulting.
 */
@Service
@Slf4j
public class DokprodSqlService extends AbstractEnvIndependentSqlService implements BestillingXmlService {

	private static final String BASE_QUERY = "SELECT " +
			"f.JOURNALPOST_ID, " +
			"d.DOKUMENT_INFO_ID, " +
			"d.DOKUMENTTYPE_ID, " +
			"fi.MOTTAKER_ID, " +
			"bd.XML_INNHOLD, " +
			"bd.OPPRETTET_DATO " +
			"FROM BREVDATA bd " +
			"LEFT JOIN DOKUMENTBESTILLING d ON bd.BREVDATA_ID = d.BREVDATA_ID " +
			"LEFT JOIN FORSENDELSE f ON f.FORSENDELSE_ID = d.FORSENDELSE_ID " +
			"LEFT JOIN FORSENDELSE_INFO fi ON fi.FORSENDELSE_INFO_ID = f.FORSENDELSE_INFO_ID ";

	public DokprodSqlService(FasitConsumer fasitConsumer) {
		super(fasitConsumer);
	}

	@Override
	public XmlResult getXmlForJpId(Long jpid, String env) {
		log.info("Prøver å hente fra dokprod");
		List<Map<String, Object>> maps = getJdbcTemplate(env).queryForList(BASE_QUERY + " WHERE f.JOURNALPOST_ID = ?", jpid);
		log.info("Har hentet fra dokprod");
		return mapToXmlResult(maps);
	}

	@Override
	public XmlResult getXmlForDokId(Long dokid, String env) {
		List<Map<String, Object>> maps = getJdbcTemplate(env).queryForList(BASE_QUERY + " WHERE d.DOKUMENT_INFO_ID = ?", dokid);
		return mapToXmlResult(maps);
	}

	@Override
	public XmlResult getXmlForMottakerId(String mottakerId, String env) {
		JdbcTemplate jdbcTemplate = getJdbcTemplate(env);
		List<Map<String, Object>> maps = jdbcTemplate.queryForList(BASE_QUERY + " WHERE fi.MOTTAKER_ID = ?" +
				" AND bd.OPPRETTET_DATO >= sysdate - 14", mottakerId);
		return mapToXmlResult(maps);
	}

	@Override
	public void ping(String env) {
		getJdbcTemplate(env).queryForObject("SELECT COUNT(1) FROM FORSENDELSE", BigInteger.class);
	}

	@Override
	protected String applicationName() {
		return "dokprod";
	}

	@Override
	protected String dataSourceName() {
		return "DokprodDS";
	}

	@Override
	protected String mottakerColumn() {
		return "MOTTAKER_ID";
	}

	@Override
	protected String datoOpprettetColumn() {
		return "OPPRETTET_DATO";
	}

	@Override
	protected String brevmalColumn() {
		return "DOKUMENTTYPE_ID";
	}

	@Override
	protected String xmlColumn() {
		return "XML_INNHOLD";
	}
}
