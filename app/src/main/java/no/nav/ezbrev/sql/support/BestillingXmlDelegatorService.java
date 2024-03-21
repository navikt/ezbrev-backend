package no.nav.ezbrev.sql.support;

import no.nav.ezbrev.domain.kode.Brevsystem;
import no.nav.ezbrev.sql.BestillingXmlService;
import org.springframework.stereotype.Service;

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
	 * @param brevsystem the brevsystem
	 * @return the BestillingXmlService
	 */
	public BestillingXmlService getForSystem(Brevsystem brevsystem) {
		return switch (brevsystem) {
			case DOKSYS -> dokprodSqlService;
			case HP -> joarkSqlService;
		};
	}
}
