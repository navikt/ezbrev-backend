package no.nav.ezbrev.prometheus;

/**
 * @author Ugur Alpay Cenar, Visma Consulting.
 */
public class PrometheusLabels {

	public static final String TYPE_TECHNICAL_EXCEPTION = "technical";
	public static final String TYPE_FUNCTIONAL_EXCEPTION = "functional";

	public static final String LABEL_NAME = "name";
	public static final String LABEL_PROCESS = "process";
	public static final String LABEL_PROCESS_CODE = "process_code";
	public static final String LABEL_CONSUMER_ID = "consumerID";
	public static final String LABEL_SERVICE = "service";
	public static final String LABEL_EVENT = "event";

	public static final String LABEL_PROCESS_CALLED = "process_called";
	public static final String LABEL_ERROR_TYPE = "error_type";
	public static final String LABEL_EXCEPTION_NAME = "exception_name";

	public static final String LABEL_FAGSYSTEM = "fagsystem";
	public static final String LABEL_FAGOMRADE = "fagomrade";
	public static final String LABEL_DOKUMENTTYPE_ID = "dokumenttypeId";
	public static final String LABEL_TILKNYTNING = "tilknytning";

	public static final String EVENT_RECEIVED = "Kall mottatt";
	public static final String EVENT_PROCESSED = "Kall ok behandlet";
	public static final String WEB_SERVICE_ENDPOINT = "Webservice endepunkt";
	public static final String UKJENT = "Ukjent";

	public static final String TILKNYTNING_HOVEDDOKUMENT = "hoveddokument";

}
