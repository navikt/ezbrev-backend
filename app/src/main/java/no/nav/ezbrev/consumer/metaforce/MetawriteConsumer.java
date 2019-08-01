package no.nav.ezbrev.consumer.metaforce;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.config.mdc.MDCConstants;
import org.datacontract.schemas._2004._07.metaforce_common.InitInstanceReturn;
import org.datacontract.schemas._2004._07.metaforce_common.InstanceReturn;
import org.datacontract.schemas._2004._07.metaforce_common.InstanceStatus;
import org.datacontract.schemas._2004._07.metaforce_common.UpdateDocReturn;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import se.metaforce.services.MWLoadInArchive;

import javax.inject.Inject;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
@Slf4j
@Component
public class MetawriteConsumer {

	private static final Logger LOGGER = LoggerFactory.getLogger(MetawriteConsumer.class);

	static final String USER_ID = "ezbrev metawrite";
	static final String EMPTY_STRING = "";

	private static final Pattern PATTERN = Pattern.compile(".+\".*leaseid=(.+?)[ \"].*");


	private final MetawriteClient client;

	public MetawriteConsumer(MetawriteClient client) {
		this.client = client;
	}

	public void finalizeMetaforceDocument(String env, String url) {
		MDC.put(MDCConstants.CONSUMER_ID, "finalizeMetaforceDocument");
		String leaseId = mapLeaseUrlToId(url);
		log.info(String.format("%s : Finalize document i env=%s med leaseId=%s og url=%s",MDC.get(MDCConstants.CONSUMER_ID),env,leaseId,url));
		InitInstanceReturn leasedInstanceInfo = client.getClient(env).mwGetLeasedInstanceInfo(leaseId);
		Integer instanceId = leasedInstanceInfo.getInstanceId();

		InstanceReturn instance = client.getClient(env).mwGetInstance(instanceId, leaseId);
		String brevmal = instance.getInstance().getLetter();
		String malfil = instance.getInstance().getMetaLogic();
		Object data = instance.getInstance().getData().getAny();

		log.info(String.format("%s brevmal:%s, malfil:%s", MDC.get(MDCConstants.CONSUMER_ID), brevmal,malfil));

		UpdateDocReturn loadInArchive = client.getClient(env).mwLoadInArchive(malfil, brevmal, EMPTY_STRING, new MWLoadInArchive.Data().withAny(data), null, instanceId, leaseId);
		Integer jobID = loadInArchive.getJobID();
		Integer docID = loadInArchive.getDocID();

		client.getClient(env).mwFinalizeInstance(InstanceStatus.END_APPROVED, leaseId, instanceId, USER_ID, EMPTY_STRING, EMPTY_STRING, jobID, docID);
	}

	String mapLeaseUrlToId(String url) {
		Matcher matcher = PATTERN.matcher(url);
		if (!matcher.find()) {
			throw new RuntimeException(String.format("cannot parse metaforce url. url=%s",url));
		}
		return matcher.group(1);
	}

	public String mapUriToEnv(String metaforceURI, String env) {
		String id = mapLeaseUrlToId(metaforceURI);
		return metaforceURI.replace(id, String.format("%s ConfigSuffix=%s", id, env));
	}

}
