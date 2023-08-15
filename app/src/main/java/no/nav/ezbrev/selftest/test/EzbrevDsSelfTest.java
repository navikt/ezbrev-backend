package no.nav.ezbrev.selftest.test;

import no.nav.ezbrev.repository.BrevpakkeRepository;
import no.nav.ezbrev.selftest.support.AbstractSelftest;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;

@Transactional
public class EzbrevDsSelfTest extends AbstractSelftest {

	@Autowired
	private BrevpakkeRepository repository;

	public EzbrevDsSelfTest() {
		super("ezbrevDS", "Internal Oracle Database");
	}

	@Override
	protected void doCheck() throws Exception {
		repository.getAll();
	}
}
