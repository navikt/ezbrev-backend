package no.nav.ezbrev.sql.support;

import com.google.common.base.Charsets;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.Lists;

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
		if (maps.isEmpty()) {
			return new XmlResult();
		}
		String mottakerId = (String) maps.get(0).get(mottakerColumn());
		LoadingCache<Long, XmlResult.Journalpost> jps = CacheBuilder.newBuilder()
				.build(new CacheLoader<Long, XmlResult.Journalpost>() {
					@Override
					public XmlResult.Journalpost load(Long key) throws Exception {
						return XmlResult.Journalpost.builder().journalpostId(key).build();
					}
				});
		maps.stream().forEach(row -> {
			try {
				jps.get(getBigDecAsLong(row, "JOURNALPOST_ID"))
						.dokument(XmlResult.Dokument.builder()
								.dokumentInfoId(getBigDecAsLong(row,"DOKUMENT_INFO_ID"))
								.time(getTimestampAndFormat(row, datoOpprettetColumn()))
								.brevmal((String) row.get(brevmalColumn()))
								.xml(getBlobAsString(row,xmlColumn()))
								.build());
			} catch (ExecutionException e) {
				throw new RuntimeException(e);
			}

		});
		List<XmlResult.Journalpost> journalposts = Lists.newArrayList(jps.asMap().values());
		journalposts.forEach(journalpost -> sort(journalpost.getDokuments()));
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


	protected JdbcTemplate getJdbcTemplate(String env) {
		try {
			return templateCache.get(env);
		} catch (ExecutionException e) {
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
