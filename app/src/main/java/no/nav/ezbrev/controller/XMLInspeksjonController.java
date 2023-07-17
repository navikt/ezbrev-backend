package no.nav.ezbrev.controller;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.config.mdc.MDCConstants;
import no.nav.ezbrev.consumer.multienv.Environment;
import no.nav.ezbrev.domain.kode.Brevsystem;
import no.nav.ezbrev.exception.EzbrevAssert;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.monitor.Monitor;
import no.nav.ezbrev.sql.BestillingXmlService;
import no.nav.ezbrev.sql.support.BestillingXmlDelegatorService;
import no.nav.ezbrev.sql.to.XmlResult;
import org.slf4j.MDC;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Andreas Skomedal, Visma Consulting.
 * @author Janita Marielle Johansen, Visma Consulting.
 */

@RestController
@RequestMapping("/rest/inspect")
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8081", "https://ezbrev-frontend.dev.intern.nav.no", "https://ezbrev-frontend-q4.dev.intern.nav.no", "http://127.0.0.1:3000"}, allowCredentials = "true")
public class XMLInspeksjonController {
	private final BestillingXmlDelegatorService bestillingXmlDelegatorService;

	public XMLInspeksjonController(BestillingXmlDelegatorService bestillingXmlDelegatorService) {
		this.bestillingXmlDelegatorService = bestillingXmlDelegatorService;
	}

	@GetMapping(value = "/{env}/{brevsystem}/jpid/{journalpostId}")
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "xmlForJpid"}, percentiles = {0.5, 0.95})
	public XmlResult xmlForJpid(@PathVariable("env") String env,
								@PathVariable("journalpostId") Long journalpostId,
								@PathVariable("brevsystem") Brevsystem brevsystem) throws EzbrevTechnicalException {
		MDC.put(MDCConstants.MDC_REQUEST_ID, "xmlForJpid");
		try {
			log.info(String.format("%s har hentet XML i env=%s med journalpostId=%s", MDC.get(MDCConstants.MDC_REQUEST_ID), env, journalpostId));
			return getForSystem(brevsystem).getXmlForJpId(journalpostId, EzbrevAssert.getEnv(env.toUpperCase()));
		} catch (Exception e) {
			log.warn(String.format("%s Det oppstod en feil under forsøk på henting av XML med env=%s, Brevsystem=%s journalpostId=%s, feilmedling=%s", MDC.get(MDCConstants.MDC_REQUEST_ID), env, journalpostId, brevsystem.toString(), e.getMessage()), e);
			throw new EzbrevTechnicalException("Det oppstod en feil under forsøk på henting av XML. Se Kibana for mer informasjon", e);
		}
	}

	@GetMapping(value = "/{env}/{brevsystem}/dokid/{dokumentInfoId}")
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "xmlForDokId"}, percentiles = {0.5, 0.95})
	public XmlResult xmlForDokId(@PathVariable("env") String env,
								 @PathVariable("dokumentInfoId") Long dokumentInfoId,
								 @PathVariable("brevsystem") Brevsystem brevsystem) throws EzbrevTechnicalException {
		MDC.put(MDCConstants.MDC_REQUEST_ID, "xmlForDokId");
		try {
			log.info(String.format("%s har hentet XML i env=%s med dokumentInfoId=%s", MDC.get(MDCConstants.MDC_REQUEST_ID), env, dokumentInfoId));
			return getForSystem(brevsystem).getXmlForDokId(dokumentInfoId, EzbrevAssert.getEnv(env.toUpperCase()));
		} catch (Exception e) {
			log.warn(String.format("%s Det oppstod en feil under forsøk på henting av XML med env=%s, dokumentInfoId=%s, feilmedling=%s",
					MDC.get(MDCConstants.MDC_REQUEST_ID), env, dokumentInfoId, e.getMessage()));
			throw new EzbrevTechnicalException(String.format("%s Det oppstod en feil under forsøk på henting av XML med feilmedling=%s",
					MDC.get(MDCConstants.MDC_REQUEST_ID), e.getMessage()));
		}
	}

	@GetMapping(value = "/{env}/{brevsystem}/hurtigmottaker/{mottakerId}")
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "xmlForMottakerIdHurtig"}, percentiles = {0.5, 0.95})
	public XmlResult xmlForMottakerIdHurtig(@PathVariable("env") String env,
											@PathVariable("mottakerId") String mottakerId,
											@PathVariable("brevsystem") Brevsystem brevsystem) throws EzbrevTechnicalException {
		MDC.put(MDCConstants.MDC_REQUEST_ID, "xmlForMottakerIdHurtig");
		try {

			log.info(String.format("%s har mottat kall til å hente  XML i env=%s med mottakerId=%s", MDC.get(MDCConstants.MDC_REQUEST_ID), env, mottakerId));
			XmlResult xmlResult = getForSystem(brevsystem).getXmlForMottakerId(mottakerId, EzbrevAssert.getEnv(env.toUpperCase()));
			xmlResult.getJournalposts().forEach(item -> {
				for (XmlResult.Dokument dok : item.getDokuments()) {
					dok.setXml(null);
				}
			});
			log.info(String.format("%s har hentet XML i env=%s med mottakerId=%s", MDC.get(MDCConstants.MDC_REQUEST_ID), env, mottakerId));
			return xmlResult;
		} catch (Exception e) {
			log.warn(String.format("%s Det oppstod en feil under forsøk på henting av XML med env=%s, mottakerId=%s, feilmedling=%s",
					MDC.get(MDCConstants.MDC_REQUEST_ID), env, mottakerId, e.getMessage()));
			throw new EzbrevTechnicalException(String.format("%s Det oppstod en feil under forsøk på henting av XML med env=%s, mottakerId=%s,  feilmedling=%s",
					MDC.get(MDCConstants.MDC_REQUEST_ID), env, mottakerId, e.getMessage()));
		}
	}

	@GetMapping(value = "/{env}/{brevsystem}/mottaker/{mottakerId}")
	@Monitor(value = "ezbrev_request", extraTags = {"process_code", "xmlForMottakerIdHurtig"}, percentiles = {0.5, 0.95})
	public XmlResult xmlForMottakerId(@PathVariable("env") String env,
									  @PathVariable("mottakerId") String mottakerId,
									  @PathVariable("brevsystem") Brevsystem brevsystem) throws EzbrevTechnicalException {
		MDC.put(MDCConstants.MDC_REQUEST_ID, "xmlForMottakerId");

		try {
			log.info(String.format("%s henter XML i env=%s med mottakerId=%s", MDC.get(MDCConstants.MDC_REQUEST_ID), env, mottakerId));
			return getForSystem(brevsystem).getXmlForMottakerId(mottakerId, EzbrevAssert.getEnv(env.toUpperCase()));
		} catch (Exception e) {
			log.warn(String.format("%s Det oppstod en feil under forsøk på henting av XML med env=%s, mottakerId=%s, brevsystem=%s, feilmedling=%s",
					MDC.get(MDCConstants.MDC_REQUEST_ID), env, mottakerId, brevsystem.toString(), e.getMessage()));
			throw new EzbrevTechnicalException(String.format("%s Det oppstod en feil under forsøk på henting av XML med env=%s, mottakerId=%s,  feilmedling=%s",
					MDC.get(MDCConstants.MDC_REQUEST_ID), env, mottakerId, e.getMessage()));
		}
	}

	private BestillingXmlService getForSystem(Brevsystem brevsystem) {
		return bestillingXmlDelegatorService.getForSystem(brevsystem);
	}
}
