package no.nav.ezbrev.sql.support;


import no.nav.ezbrev.domain.kode.Brevsystem;
import no.nav.ezbrev.sql.BestillingXmlService;
import org.springframework.stereotype.Service;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
@Service
public class BestillingXmlDelegatorService {

	private final JoarkSqlService joarkSqlService;
	private final DokprodSqlService dokprodSqlService;

	public BestillingXmlDelegatorService(JoarkSqlService joarkSqlService,
										 DokprodSqlService dokprodSqlService) {
		this.joarkSqlService = joarkSqlService;
		this.dokprodSqlService = dokprodSqlService;
	}

	/**
	 * Get for system
	 *
	 * @param brevsystem name of system
	 * @return the BestillingXmlService, defaults to Doksys on failure
	 */
	public BestillingXmlService getForSystem(String brevsystem) {
		Brevsystem system;
		try {
			system = Brevsystem.valueOf(brevsystem);
		} catch (Exception e) {
			system = Brevsystem.DOKSYS;
		}
		return getForSystem(system);
	}

	/**
	 * Get for system
	 *
	 * @param brevsystem the brevsystem
	 * @return the BestillingXmlService
	 */
	public BestillingXmlService getForSystem(Brevsystem brevsystem) {
		switch (brevsystem) {
			case DOKSYS:
				return dokprodSqlService;
			case HP:
				return joarkSqlService;
		}
		return null;
	}
}
