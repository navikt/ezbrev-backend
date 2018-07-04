package no.nav.ezbrev.sql;


import no.nav.ezbrev.sql.to.XmlResult;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
public interface BestillingXmlService {

	XmlResult getXmlForJpId(Long jpid, String env);

	XmlResult getXmlForDokId(Long dokid, String env);

	XmlResult getXmlForMottakerId(String mottakerId, String env);

	void ping(String env);
}
