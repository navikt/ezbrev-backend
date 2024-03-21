package no.nav.ezbrev.consumer.metaforce;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.config.mdc.MDCConstants;
import no.nav.ezbrev.consumer.multienv.Environment;
import org.datacontract.schemas._2004._07.metaforce_common.InitInstanceReturn;
import org.datacontract.schemas._2004._07.metaforce_common.InstanceReturn;
import org.datacontract.schemas._2004._07.metaforce_common.InstanceStatus;
import org.datacontract.schemas._2004._07.metaforce_common.UpdateDocReturn;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import se.metaforce.services.MWLoadInArchive;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static java.lang.String.format;
import static no.nav.ezbrev.config.mdc.MDCConstants.CONSUMER_ID;

@Slf4j
@Component
public class MetawriteConsumer {

	static final String USER_ID = "ezbrev metawrite";
	static final String EMPTY_STRING = "";

	private static final Pattern PATTERN = Pattern.compile(".+\".*leaseid=(.+?)[ \"].*");

	private final MetawriteClient client;

	public MetawriteConsumer(MetawriteClient client) {
		this.client = client;
	}

	public void finalizeMetaforceDocument(Environment env, String url) {
		MDC.put(CONSUMER_ID, "finalizeMetaforceDocument");
		String leaseId = mapLeaseUrlToId(url);
		log.info(format("%s : Finalize document i env=%s med leaseId=%s og url=%s", MDC.get(CONSUMER_ID), env, leaseId, url));

		InitInstanceReturn leasedInstanceInfo = client.getClient(env).mwGetLeasedInstanceInfo(leaseId);
		Integer instanceId = leasedInstanceInfo.getInstanceId();

		InstanceReturn instance = client.getClient(env).mwGetInstance(instanceId, leaseId);
		String brevmal = instance.getInstance().getLetter();
		String malfil = instance.getInstance().getMetaLogic();
		Object data = instance.getInstance().getData().getAny();

		log.info(format("%s brevmal:%s, malfil:%s", MDC.get(CONSUMER_ID), brevmal, malfil));

		UpdateDocReturn loadInArchive = client.getClient(env).mwLoadInArchive(malfil, brevmal, EMPTY_STRING, getWrappedData(data), null, instanceId, leaseId);
		Integer jobID = loadInArchive.getJobID();
		Integer docID = loadInArchive.getDocID();

		client.getClient(env).mwFinalizeInstance(InstanceStatus.END_APPROVED, leaseId, instanceId, USER_ID, EMPTY_STRING, EMPTY_STRING, jobID, docID);
	}

	private static MWLoadInArchive.Data getWrappedData(Object data) {
		MWLoadInArchive.Data dataWrapper = new MWLoadInArchive.Data();
		dataWrapper.setAny(data);
		return dataWrapper;
	}

	String mapLeaseUrlToId(String url) {
		Matcher matcher = PATTERN.matcher(url);
		if (!matcher.find()) {
			throw new RuntimeException(format("cannot parse metaforce url. url=%s", url));
		}
		return matcher.group(1);
	}

}
