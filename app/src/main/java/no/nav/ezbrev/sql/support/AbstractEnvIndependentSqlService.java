package no.nav.ezbrev.sql.support;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.XSlf4j;
import no.nav.brevogarkiv.common.fasit.FasitClient;
import no.nav.ezbrev.consumer.fasit.FasitConsumer;
import no.nav.ezbrev.sql.to.XmlResult;
import no.nav.ezbrev.util.ToUtils;
import oracle.jdbc.pool.OracleDataSource;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import static java.util.Collections.sort;

/**
 * Abstract Class containing shared logic for Sql Services
 *
 * @author Andreas Skomedal, Visma Consulting.
 */
@Slf4j
public abstract class AbstractEnvIndependentSqlService {


	private final FasitConsumer fasitConsumer;

	public AbstractEnvIndependentSqlService(FasitConsumer fasitConsumer) {
		this.fasitConsumer = fasitConsumer;
	}

	private LoadingCache<String, JdbcTemplate> templateCache = CacheBuilder.newBuilder()
			.expireAfterWrite(60, TimeUnit.MINUTES)
			.build(new CacheLoader<String, JdbcTemplate>() {
				@Override
				public JdbcTemplate load(String key) throws Exception {
					FasitClient.Datasource datasource = fasitConsumer.findDataSourceForEnv(applicationName(), dataSourceName(), key);
					OracleDataSource ds = new OracleDataSource();
					ds.setUser(datasource.getUser());
					ds.setPassword(datasource.getPwd());
					ds.setURL(datasource.getUrl());
					return new JdbcTemplate(ds);
				}
			});

	protected XmlResult mapToXmlResult(List<Map<String, Object>> maps) {
		log.info("Forsøker å mappe resultatet ");
		if (maps.isEmpty()) {
			return new XmlResult();
		}
		String mottakerId = (String) maps.get(0).get(mottakerColumn());
		log.info("mottakerId= " + mottakerId);
		log.info("Bygger cache");
		LoadingCache<Long, XmlResult.Journalpost> jps = CacheBuilder.newBuilder()
				.build(new CacheLoader<Long, XmlResult.Journalpost>() {
					@Override
					public XmlResult.Journalpost load(Long key) throws Exception {
						return XmlResult.Journalpost.builder().journalpostId(key).build();
					}
				});
		log.info("cache bygget");
		maps.stream().forEach(row -> {
			try {
				jps.get(getBigDecAsLong(row, "JOURNALPOST_ID"))
						.dokument(XmlResult.Dokument.builder()
								.dokumentInfoId(getBigDecAsLong(row, "DOKUMENT_INFO_ID"))
								.time(getTimestampAndFormat(row, datoOpprettetColumn()))
								.brevmal((String) row.get(brevmalColumn()))
								.xml(getBlobAsString(row, xmlColumn()))
								.build());
			} catch (ExecutionException e) {
				log.error("Feilet under mapping " + e.getMessage());
				throw new RuntimeException(e);
			}

		});
		List<XmlResult.Journalpost> journalposts = Lists.newArrayList(jps.asMap().values());
		log.info("Har opprettet journalposts");
		journalposts.forEach(journalpost -> sort(journalpost.getDokuments()));
		journalposts.forEach(journalpost -> log.info(""+journalpost.getJournalpostId()));
		log.info("Har sortert journalposts");
		sort(journalposts);
		log.info("sort v2");
		return XmlResult.builder()
				.mottakerId(mottakerId)
				.journalposts(journalposts)
				.build();

	}

	protected String getTimestampAndFormat(Map<String, Object> row, String column) {
		Timestamp timestamp = (Timestamp) row.get(column);
		return ToUtils.format(timestamp.toLocalDateTime());
	}

	protected String getBlobAsString(Map<String, Object> row, String column) {
		return new String(((byte[]) row.get(column)), StandardCharsets.UTF_8);
	}

	protected Long getBigDecAsLong(Map<String, Object> row, String column) {
		Object n = row.get(column);
		if (n == null) {
			return -1L;
		}
		return ((BigDecimal) n).longValue();
	}


	protected JdbcTemplate getJdbcTemplate(String env) {
		try {
			return templateCache.get(env);
		} catch (ExecutionException e) {
			log.error("Fant ikke jdbcTemplate for env=%s", env);
			throw new RuntimeException(e);
		}
	}

	protected abstract String applicationName();

	protected abstract String dataSourceName();

	protected abstract String mottakerColumn();

	protected abstract String datoOpprettetColumn();

	protected abstract String brevmalColumn();

	protected abstract String xmlColumn();
}
