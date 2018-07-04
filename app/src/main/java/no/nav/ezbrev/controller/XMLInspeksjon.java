package no.nav.ezbrev.controller;

import no.nav.ezbrev.domain.kode.Brevsystem;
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
public class XMLInspeksjon {
    @Inject
    private BestillingXmlDelegatorService bestillingXmlDelegatorService;

    @GetMapping(value = "/{env}/{brevsystem}/jpid/{journalpostId}")
    public XmlResult xmlForJpid(@PathVariable("env") String env,
                                @PathVariable("journalpostId") Long journalpostId,
//                                @RequestParam(value = "brevsystem", required = false) Brevsystem brevsystem) {
                                @PathVariable("brevsystem") Brevsystem brevsystem) {
        return getForSystem(brevsystem).getXmlForJpId(journalpostId, env);
    }

    @GetMapping(value = "/{env}/dokid/{dokumentInfoId}")
    public XmlResult xmlForDokId(@PathVariable("env") String env,
                                 @PathVariable("dokumentInfoId") Long dokumentInfoId,
                                 @RequestParam(value = "brevsystem", required = false) Brevsystem brevsystem) {
        return getForSystem(brevsystem).getXmlForDokId(dokumentInfoId, env);
    }

    @GetMapping(value = "/{env}/mottaker/{mottakerId}")
    public XmlResult xmlForMottakerId(@PathVariable("env") String env,
                                      @PathVariable("mottakerId") String mottakerId,
                                      @RequestParam(value = "brevsystem", required = false) Brevsystem brevsystem) {
        return getForSystem(brevsystem).getXmlForMottakerId(mottakerId, env);
    }

    private BestillingXmlService getForSystem(Brevsystem brevsystem) {
        return bestillingXmlDelegatorService.getForSystem(brevsystem);
    }
}
