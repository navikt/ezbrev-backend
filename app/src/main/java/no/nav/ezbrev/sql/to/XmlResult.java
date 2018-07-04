package no.nav.ezbrev.sql.to;


import com.google.common.collect.Lists;

import java.util.List;

/**
 * @author Andreas Skomedal, Visma Consulting.
 */
public class XmlResult {

	private String mottakerId;
	private List<Journalpost> journalposts;

	public String getMottakerId() {
		return mottakerId;
	}

	public void setMottakerId(String mottakerId) {
		this.mottakerId = mottakerId;
	}

	public List<Journalpost> getJournalposts() {
		return journalposts;
	}

	public void setJournalposts(List<Journalpost> journalposts) {
		this.journalposts = journalposts;
	}

	public static class Journalpost implements Comparable<Journalpost> {
		private Long journalpostId;
		private List<Dokument> dokuments = Lists.newArrayList();

		public Long getJournalpostId() {
			return journalpostId;
		}

		public void setJournalpostId(Long journalpostId) {
			this.journalpostId = journalpostId;
		}

		public List<Dokument> getDokuments() {
			return dokuments;
		}

		public void setDokuments(List<Dokument> dokuments) {
			this.dokuments = dokuments;
		}

		public Journalpost journalpostId(Long journalpostId) {
			this.journalpostId = journalpostId;
			return this;
		}

		public Journalpost dokument(Dokument dokument) {
			this.dokuments.add(dokument);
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

	public static class Dokument implements Comparable<Dokument> {
		private Long dokumentInfoId;
		private String time;
		private String brevmal;
		private String xml;

		public Long getDokumentInfoId() {
			return dokumentInfoId;
		}

		public void setDokumentInfoId(Long dokumentInfoId) {
			this.dokumentInfoId = dokumentInfoId;
		}

		public String getTime() {
			return time;
		}

		public void setTime(String time) {
			this.time = time;
		}

		public String getBrevmal() {
			return brevmal;
		}

		public void setBrevmal(String brevmal) {
			this.brevmal = brevmal;
		}

		public String getXml() {
			return xml;
		}

		public void setXml(String xml) {
			this.xml = xml;
		}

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
