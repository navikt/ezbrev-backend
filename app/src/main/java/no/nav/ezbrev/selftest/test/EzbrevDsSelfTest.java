package no.nav.ezbrev.selftest.test;

import no.nav.ezbrev.repository.BrevpakkeRepository;
import no.nav.ezbrev.selftest.support.AbstractSelftest;
import org.springframework.stereotype.Service;

import javax.inject.Inject;
import javax.transaction.Transactional;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
@Transactional
public class EzbrevDsSelfTest extends AbstractSelftest {

	@Inject
	private BrevpakkeRepository repository;

	public EzbrevDsSelfTest() {
		super("ezbrevDS", "Internal Oracle Database");
	}

	@Override
	protected void doCheck() throws Exception {
		repository.findAll();
	}
}
