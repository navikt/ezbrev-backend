package no.nav.ezbrev.config.cxf;

import no.nav.ezbrev.config.alias.DokprodV2Alias;
import no.nav.ezbrev.config.alias.NavAppCertAlias;
import no.nav.modig.security.ws.SystemSAMLOutInterceptor;
import no.nav.tjeneste.virksomhet.dokumentproduksjon.v2.binding.DokumentproduksjonV2;
import org.apache.cxf.ws.addressing.WSAddressingFeature;
import org.springframework.boot.autoconfigure.AutoConfigurationPackage;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.xml.namespace.QName;


/**
 * Spring config for Dokumentproduksjon V3 CXF Endpoint
 *
 * @author Olav Røstvold Thorsen, Visma Consulting
 */
@Configuration
public class DokumentProduksjonV2Config extends AbstractCxfEndpointConfig {

	private static final String NAMESPACE = "http://nav.no/tjeneste/virksomhet/dokumentproduksjon/v2/Binding";

	private static final QName DOKPROD_V2_PORT_QNAME = new QName(NAMESPACE, "Dokumentproduksjon_v2Port");
	private static final QName DOKPROD_V2_SERVICE_QNAME = new QName(NAMESPACE, "Dokumentproduksjon_v2");

	public static final String WSDL_URL = "wsdl/no/nav/tjeneste/virksomhet/dokumentproduksjon/v2/Binding.wsdl";


	@Bean
	public DokumentproduksjonV2 dokumentproduksjonV2(DokprodV2Alias dokprodV2Alias, NavAppCertAlias navAppCertAlias) {

		navAppCertAlias.postConstruct();

		setWsdlUrl(WSDL_URL);
		setEndpointName(DOKPROD_V2_PORT_QNAME);
		setServiceName(DOKPROD_V2_SERVICE_QNAME);
		setAdress(dokprodV2Alias.getUrl());
		setReceiveTimeout(dokprodV2Alias.getReadtimeoutms());
		setConnectTimeout(dokprodV2Alias.getConnecttimeoutms());
		addFeature(new WSAddressingFeature());
		DokumentproduksjonV2 v2 = createPort(DokumentproduksjonV2.class);
		configureSTSSamlToken(v2);
		return v2;
	}

}