package no.nav.ezbrev.controller;

import no.nav.ezbrev.domain.kode.Brevsystem;
import no.nav.ezbrev.exception.EzbrevAssert;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.sql.BestillingXmlService;
import no.nav.ezbrev.sql.support.BestillingXmlDelegatorService;
import no.nav.ezbrev.sql.to.XmlResult;
import org.springframework.web.bind.annotation.*;

import javax.inject.Inject;

/**
 * @author Andreas Skomedal, Visma Consulting.
 * @author Janita Marielle Johansen, Visma Consulting.
 */

@RestController
@RequestMapping("/rest/inspect")
@CrossOrigin(origins = {"http://localhost:3000", "https://ezbrev-frontend-t4.nais.preprod.local", "http://127.0.0.1:3000"}, allowCredentials = "true")
public class XMLInspeksjonController {
    @Inject
    private BestillingXmlDelegatorService bestillingXmlDelegatorService;

    @GetMapping(value = "/{env}/{brevsystem}/jpid/{journalpostId}")
    public XmlResult xmlForJpid(@PathVariable("env") String env,
                                @PathVariable("journalpostId") Long journalpostId,
                                @PathVariable("brevsystem") Brevsystem brevsystem) throws EzbrevFunctionalException {
        return getForSystem(brevsystem).getXmlForJpId(journalpostId, env);
    }

    @GetMapping(value = "/{env}/{brevsystem}/dokid/{dokumentInfoId}")
    public XmlResult xmlForDokId(@PathVariable("env") String env,
                                 @PathVariable("dokumentInfoId") Long dokumentInfoId,
                                 @PathVariable("brevsystem") Brevsystem brevsystem) {
        return getForSystem(brevsystem).getXmlForDokId(dokumentInfoId, env);
    }

    @GetMapping(value = "/{env}/{brevsystem}/mottaker/{mottakerId}")
    public XmlResult xmlForMottakerId(@PathVariable("env") String env,
                                      @PathVariable("mottakerId") String mottakerId,
                                      @PathVariable("brevsystem") Brevsystem brevsystem) {
        return getForSystem(brevsystem).getXmlForMottakerId(mottakerId, env);
    }

    private BestillingXmlService getForSystem(Brevsystem brevsystem) {
        return bestillingXmlDelegatorService.getForSystem(brevsystem);
    }
}
