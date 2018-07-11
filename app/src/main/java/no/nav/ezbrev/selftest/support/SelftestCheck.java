package no.nav.ezbrev.selftest.support;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Json response for selftest and TO object for thymeleaf page for individual check
 *
 * @author Andreas Skomedal, Visma Consulting.
 */
@Data
public class SelftestCheck {

	private String endpoint;
	private String description;
	private String errorMessage;
	private String stackTrace;
	private Result result = Result.OK;
	private Long responseTime;

	@JsonProperty("resultText")
	public Result getResult() {
		return result;
	}

	public void setResult(Result result) {
		this.result = result;
	}

	@JsonProperty("result")
	public Integer getResultVal() {
		return result.auraCode;
	}

	@JsonIgnore
	public Long getResponseTime() {
		return responseTime;
	}

	public void setResponseTime(Long responseTime) {
		this.responseTime = responseTime;
	}

	@JsonProperty("responseTime")
	public String getResponseTimeString() {
		return responseTime + " ms";
	}

	@Override
	public String toString() {
		return "SelftestCheck{" +
				"result=" + result +
				", endpoint='" + endpoint + '\'' +
				", errorMessage='" + errorMessage + '\'' +
				'}';
	}
}
