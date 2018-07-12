package no.nav.ezbrev.selftest.support;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.collect.Lists;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Json response for selftest and TO object for thymeleaf page
 *
 * @author Andreas Skomedal, Visma Consulting.
 */
@Data
public class SelftestResponse {

	private String application;
	private String version;
	private String node;
	private LocalDateTime timestamp = LocalDateTime.now();
	private List<SelftestCheck> checks = Lists.newArrayList();

	@JsonIgnore
	public LocalDateTime getTimestamp() {
		return timestamp;
	}

	@JsonProperty("timestamp")
	public String getTimestampText() {
		return timestamp.toString();
	}

	@JsonProperty("aggregateResultText")
	public Result getAggregateResult() {
		Result result = Result.OK;
		for (SelftestCheck check : checks) {
			result = result.ordinal() < check.getResult().ordinal() ? check.getResult() : result;
		}
		return result;
	}

	@JsonProperty("aggregate_result")
	public Integer getAggregateResultVal() {
		return getAggregateResult().auraCode;
	}

	public List<SelftestCheck> getChecks() {
		return checks;
	}

	public String getAggregateResponseTime() {
		long time = 0;
		for (SelftestCheck check : checks) {
			time += check.getResponseTime();
		}
		return time + " ms";
	}

	@Override
	public String toString() {
		return "SelftestResponse{" +
				"result=" + getAggregateResult() +
				", checks=" + checks +
				'}';
	}

	public boolean isError() {
		return getAggregateResult() == Result.ERROR;
	}

	public void addCheck(SelftestCheck check) {
		this.checks.add(check);
	}

}
