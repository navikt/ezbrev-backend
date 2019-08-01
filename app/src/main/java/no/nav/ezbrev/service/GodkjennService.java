package no.nav.ezbrev.service;


import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.config.mdc.MDCConstants;
import no.nav.ezbrev.domain.kode.FiltypeKode;
import no.nav.ezbrev.domain.objects.Brevdata;
import no.nav.ezbrev.domain.objects.Dokumentvariant;
import no.nav.ezbrev.domain.objects.FilInfo;
import no.nav.ezbrev.domain.to.Godkjenn;
import no.nav.ezbrev.exception.EzbrevFunctionalException;
import no.nav.ezbrev.repository.BrevdataRepository;
import no.nav.ezbrev.repository.DokumentVariantRepository;
import no.nav.ezbrev.repository.FilinfoRepository;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import javax.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


@Component
@Transactional
@Slf4j
public class GodkjennService {

	private final BrevdataRepository brevdataRepository;
	private final DokumentVariantRepository dokumentVariantRepository;
	private final FilinfoRepository filinfoRepository;


	public GodkjennService(BrevdataRepository brevdataRepository, DokumentVariantRepository dokumentVariantRepository,
						   FilinfoRepository filinfoRepository) {
		this.brevdataRepository = brevdataRepository;
		this.dokumentVariantRepository = dokumentVariantRepository;
		this.filinfoRepository = filinfoRepository;
	}


	public void godkjennBrevdata(Godkjenn godkjenn) throws EzbrevFunctionalException {

		Optional<Brevdata> optionalBrevdata = brevdataRepository.findBrevdataByBrevdataId(godkjenn.getBrevdataId());
		Dokumentvariant dokumentvariant = optionalBrevdata.map(brevdata -> {
			Dokumentvariant dokumentvariantOld = dokumentVariantRepository.findDokumentvariantByBrevdata(brevdata);
			Dokumentvariant dokumentvariantNew = createDokumentvariant(godkjenn, brevdata, dokumentvariantOld);
			dokumentVariantRepository.delete(dokumentvariantOld);
			dokumentVariantRepository.save(dokumentvariantNew);
			return dokumentvariantNew;
		}).orElseThrow(() ->
				new EzbrevFunctionalException(String.format("Fant ikke brevdata med brevdataId=%s", optionalBrevdata.get().getBrevdataId())));

		savePdf(godkjenn, dokumentvariant);
	}


	private Dokumentvariant createDokumentvariant(Godkjenn godkjenn, Brevdata brevdata, Dokumentvariant dokumentvariant) {

		return Dokumentvariant.builder()
				.dokumentvariantId(dokumentvariant.getDokumentvariantId())
				.godkjentAv(MDC.get(MDCConstants.USER_ID))
				.beskrivelse(godkjenn.getBeskrivelse())
				.godkjentDato(LocalDateTime.now())
				.godkjentMiljoe(godkjenn.getEnv())
				.dokumentmal(brevdata.getDokumentmal())
				.brevdata(brevdata)
				.erRedigert(false)
				.build();

	}


	private void savePdf(Godkjenn godkjenn, Dokumentvariant dokumentvariant) {
		filinfoRepository.save(FilInfo.builder()
				.dokumentvariant(dokumentvariant)
				.fil(godkjenn.getPdf())
				.filtypeKode(FiltypeKode.PDF)
				.filnavn("page_pdf")
				.build());
	}


}