package no.nav.ezbrev.controller;

import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.domain.kode.Brevsystem;
import no.nav.ezbrev.exception.EzbrevTechnicalException;
import no.nav.ezbrev.sql.BestillingXmlService;
import no.nav.ezbrev.sql.support.BestillingXmlDelegatorService;
import no.nav.ezbrev.sql.to.XmlResult;
import org.springframework.web.bind.annotation.*;
import no.nav.ezbrev.sql.to.XmlResult;

import javax.inject.Inject;
import java.util.stream.Collectors;

/**
 * @author Andreas Skomedal, Visma Consulting.
 * @author Janita Marielle Johansen, Visma Consulting.
 */

@RestController
@RequestMapping("/rest/inspect")
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8081", "https://ezbrev-frontend-t4.nais.preprod.local", "http://127.0.0.1:3000"}, allowCredentials = "true")
public class XMLInspeksjonController {
    @Inject
    private BestillingXmlDelegatorService bestillingXmlDelegatorService;

    @GetMapping(value = "/{env}/{brevsystem}/jpid/{journalpostId}")
    public XmlResult xmlForJpid(@PathVariable("env") String env,
                                @PathVariable("journalpostId") Long journalpostId,
                                @PathVariable("brevsystem") Brevsystem brevsystem)
            throws EzbrevTechnicalException {
        try{
            return getForSystem(brevsystem).getXmlForJpId(journalpostId, env);
        } catch (Exception e){
            log.warn("Det oppstod en feil under forsøk på henting av XML", e);
            throw new EzbrevTechnicalException("Det oppstod en feil under forsøk på henting av XML. Se Kibana for mer informasjon", e);
        }
    }

    @GetMapping(value = "/{env}/{brevsystem}/dokid/{dokumentInfoId}")
    public XmlResult xmlForDokId(@PathVariable("env") String env,
                                 @PathVariable("dokumentInfoId") Long dokumentInfoId,
                                 @PathVariable("brevsystem") Brevsystem brevsystem)
            throws EzbrevTechnicalException {
        try{
            return getForSystem(brevsystem).getXmlForDokId(dokumentInfoId, env);
        } catch (Exception e){
            log.warn("Det oppstod en feil under forsøk på henting av XML", e);
            throw new EzbrevTechnicalException("Det oppstod en feil under forsøk på henting av XML. Se Kibana for mer informasjon", e);
        }
    }

    @GetMapping(value = "/{env}/{brevsystem}/hurtigmottaker/{mottakerId}")
    public XmlResult xmlForMottakerIdHurtig(@PathVariable("env") String env,
                                      @PathVariable("mottakerId") String mottakerId,
                                      @PathVariable("brevsystem") Brevsystem brevsystem)
            throws EzbrevTechnicalException{
        try{
            XmlResult xmlResult = getForSystem(brevsystem).getXmlForMottakerId(mottakerId, env);
            xmlResult.getJournalposts().forEach(item -> {
                for(XmlResult.Dokument dok : item.getDokuments()){
                    dok.setXml(null);
                }
            });
            return xmlResult;
        } catch (Exception e){
            log.warn("Det oppstod en feil under forsøk på henting av XML", e);
            throw new EzbrevTechnicalException("Det oppstod en feil under forsøk på henting av XML. Se Kibana for mer infomasjon", e);
        }
    }

    @GetMapping(value = "/{env}/{brevsystem}/mottaker/{mottakerId}")
    public XmlResult xmlForMottakerId(@PathVariable("env") String env,
                                      @PathVariable("mottakerId") String mottakerId,
                                      @PathVariable("brevsystem") Brevsystem brevsystem)
            throws EzbrevTechnicalException{
        try{
            return getForSystem(brevsystem).getXmlForMottakerId(mottakerId, env);
        } catch (Exception e){
            log.warn("Det oppstod en feil under forsøk på henting av XML", e);
            throw new EzbrevTechnicalException("Det oppstod en feil under forsøk på henting av XML. Se Kibana for mer infomasjon", e);
        }
    }

    private BestillingXmlService getForSystem(Brevsystem brevsystem) {
        return bestillingXmlDelegatorService.getForSystem(brevsystem);
    }
}
