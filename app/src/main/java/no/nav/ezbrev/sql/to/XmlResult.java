package no.nav.ezbrev.sql.to;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class XmlResult {

	private String mottakerId;
	private List<Journalpost> journalposts;
	private Dokument dokument;

	@Getter
	@Setter
	@Builder
	public static class Journalpost implements Comparable<Journalpost> {
		private Long journalpostId;
		private List<Dokument> dokuments;

		public Journalpost journalpostId(Long journalpostId) {
			this.journalpostId = journalpostId;
			return this;
		}

		public Journalpost dokument(Dokument dokument) {
			if (dokuments == null) {
				dokuments = new ArrayList<>();
				log.info("Dokuments er null. Lager ny liste.");
			}
			dokuments.add(dokument);
			return this;
		}

		/**
		 * sort newest ids first
		 */
		@Override
		public int compareTo(Journalpost o) {
			return o.getJournalpostId().compareTo(getJournalpostId());
		}
	}

	@Getter
	@Setter
	@Builder
	public static class Dokument implements Comparable<Dokument> {
		private Long dokumentInfoId;
		private String time;
		private String brevmal;
		private String xml;


		public Dokument dokumentInfoId(Long dokumentInfoId) {
			this.dokumentInfoId = dokumentInfoId;
			return this;
		}

		public Dokument time(String time) {
			this.time = time;
			return this;
		}

		public Dokument brevmal(String brevmal) {
			this.brevmal = brevmal;
			return this;
		}

		public Dokument xml(String xml) {
			this.xml = xml;
			return this;
		}

		/**
		 * sort newest ids first
		 */
		@Override
		public int compareTo(Dokument o) {
			return o.getDokumentInfoId().compareTo(getDokumentInfoId());
		}
	}


	public XmlResult mottakerId(String mottakerId) {
		this.mottakerId = mottakerId;
		return this;
	}

	public XmlResult journalposts(List<Journalpost> journalposts) {
		this.journalposts = journalposts;
		return this;
	}

}
