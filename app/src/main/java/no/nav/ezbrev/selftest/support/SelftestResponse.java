package no.nav.ezbrev.selftest.support;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.collect.Lists;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

import static no.nav.ezbrev.selftest.support.Result.ERROR;
import static no.nav.ezbrev.selftest.support.Result.OK;

/**
 * Json response for selftest and TO object for thymeleaf page
 */
@Data
public class SelftestResponse {

	private String application;
	private String version;
	private String node;
	private LocalDateTime timestamp = LocalDateTime.now();
	private List<SelftestCheck> checks = Lists.newArrayList();

	@JsonProperty("timestamp")
	public String getTimestampText() {
		return timestamp.toString();
	}

	@JsonProperty("aggregateResultText")
	public Result getAggregateResult() {
		Result result = OK;
		for (SelftestCheck check : checks) {
			result = result.ordinal() < check.getResult().ordinal() ? check.getResult() : result;
		}
		return result;
	}

	@JsonProperty("aggregate_result")
	public Integer getAggregateResultVal() {
		return getAggregateResult().auraCode;
	}

	@Override
	public String toString() {
		return "SelftestResponse{" +
				"result=" + getAggregateResult() +
				", checks=" + checks +
				'}';
	}

	public boolean isError() {
		return getAggregateResult() == ERROR;
	}

	public void addCheck(SelftestCheck check) {
		this.checks.add(check);
	}

}
