package no.nav.ezbrev.sql;


import no.nav.ezbrev.consumer.multienv.Environment;
import no.nav.ezbrev.sql.to.XmlResult;

public interface BestillingXmlService {

	XmlResult getXmlForJpId(Long jpid, Environment env);

	XmlResult getXmlForDokId(Long dokid, Environment env);

	XmlResult getXmlForMottakerId(String mottakerId, Environment env);

	void ping(Environment env);
}
