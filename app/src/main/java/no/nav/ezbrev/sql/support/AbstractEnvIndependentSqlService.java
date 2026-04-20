package no.nav.ezbrev.sql.support;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.config.DatasourceConfig;
import no.nav.ezbrev.consumer.multienv.Environment;
import no.nav.ezbrev.consumer.multienv.MultiEnvironmentServiceLookup;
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

@Slf4j
public abstract class AbstractEnvIndependentSqlService {


	private final LoadingCache<Environment, JdbcTemplate> templateCache;

	public AbstractEnvIndependentSqlService(MultiEnvironmentServiceLookup multiEnvironmentServiceLookup) {
		templateCache = CacheBuilder.newBuilder()
				.expireAfterWrite(60, TimeUnit.MINUTES)
				.build(new CacheLoader<>() {
					@Override
					public JdbcTemplate load(Environment key) throws Exception {
						DatasourceConfig datasource = multiEnvironmentServiceLookup.findDataSourceForEnv(dataSourceName(), key);
						OracleDataSource ds = new OracleDataSource();
						ds.setUser(datasource.username());
						ds.setPassword(datasource.password());
						ds.setURL(datasource.jdbcUrl());
						return new JdbcTemplate(ds);
					}
				});
	}

	protected XmlResult mapToXmlResult(List<Map<String, Object>> maps) {
		if (maps.isEmpty()) {
			return new XmlResult();
		}
		String mottakerId = (String) maps.getFirst().get(mottakerColumn());
		LoadingCache<Long, XmlResult.Journalpost> jps = CacheBuilder.newBuilder()
				.build(new CacheLoader<Long, XmlResult.Journalpost>() {
					@Override
					public XmlResult.Journalpost load(Long key) throws Exception {
						return XmlResult.Journalpost.builder().journalpostId(key).build();
					}
				});
		maps.forEach(row -> {
			try {
				jps.get(getBigDecAsLong(row, "JOURNALPOST_ID"))
						.dokument(XmlResult.Dokument.builder()
								.dokumentInfoId(getBigDecAsLong(row, "DOKUMENT_INFO_ID"))
								.time(getTimestampAndFormat(row, datoOpprettetColumn()))
								.brevmal((String) row.get(brevmalColumn()))
								.xml(getBlobAsString(row, xmlColumn()))
								.build());
			} catch (ExecutionException e) {
				log.error("Feilet under mapping {}", e.getMessage());
				throw new RuntimeException(e);
			}

		});
		List<XmlResult.Journalpost> journalposts = Lists.newArrayList(jps.asMap().values());
		journalposts.forEach(journalpost -> sort(journalpost.getDokuments()));
		journalposts.forEach(journalpost -> log.info("{}", journalpost.getJournalpostId()));
		sort(journalposts);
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


	protected JdbcTemplate getJdbcTemplate(Environment env) {
		try {
			return templateCache.get(env);
		} catch (ExecutionException e) {
			log.error("Fant ikke jdbcTemplate for env={}", env);
			throw new RuntimeException(e);
		}
	}

	protected abstract MultiEnvironmentServiceLookup.Datasources dataSourceName();

	protected abstract String mottakerColumn();

	protected abstract String datoOpprettetColumn();

	protected abstract String brevmalColumn();

	protected abstract String xmlColumn();
}
