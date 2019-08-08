CREATE TABLE BREVDATA (
  brevdata_id      NUMBER(19, 0)     NOT NULL,
  dokumentmal_id   NUMBER(19, 0),
  beskrivelse      VARCHAR2(255) NOT NULL,
  brevdata_versjon VARCHAR2(255),
  xml_innhold      CLOB              NOT NULL,
  endret_av        VARCHAR2(255),
  endret_dato      TIMESTAMP,
  opprettet_av     VARCHAR2(255) NOT NULL,
  opprettet_dato   TIMESTAMP         NOT NULL,
  versjon          NUMBER(19, 0)     NOT NULL,
  CONSTRAINT XPBREVDATA PRIMARY KEY (brevdata_id)
);

CREATE INDEX XIF1BREVDATA ON BREVDATA
(dokumentmal_id ASC);

CREATE TABLE BREVPAKKE (
  brevpakke_id         NUMBER(19, 0)     NOT NULL,
  forrige_brevpakke_id NUMBER(19, 0),
  brevpakke_versjon    VARCHAR2(255) NOT NULL,
  leveranse            VARCHAR2(255) NOT NULL,
  navn                 VARCHAR2(255) NOT NULL,
  endret_av            VARCHAR2(255),
  endret_dato          TIMESTAMP,
  opprettet_av         VARCHAR2(255) NOT NULL,
  opprettet_dato       TIMESTAMP         NOT NULL,
  versjon              NUMBER(19, 0)     NOT NULL,
  CONSTRAINT XPBREVPAKKE PRIMARY KEY (brevpakke_id)
);

CREATE INDEX XIF1BREVPAKKE ON BREVPAKKE
(forrige_brevpakke_id ASC);

CREATE UNIQUE INDEX XVBREVPAKKE ON BREVPAKKE
(navn, brevpakke_versjon);

CREATE TABLE DOKUMENTMAL (
  dokumentmal_id    NUMBER(19, 0)     NOT NULL,
  brevpakke_id      NUMBER(19, 0)     NOT NULL,
  malId             VARCHAR2(255) NOT NULL,
  dokumenttype_id   VARCHAR2(255),
  mal_versjon       VARCHAR2(255),
  mal_xsd_referanse VARCHAR2(255),
  redigerbar        CHAR              NOT NULL,
  tittel            VARCHAR2(255) NOT NULL,
  endret_av         VARCHAR2(255),
  endret_dato       TIMESTAMP,
  opprettet_av      VARCHAR2(255) NOT NULL,
  opprettet_dato    TIMESTAMP         NOT NULL,
  versjon           NUMBER(19, 0)     NOT NULL,
  CONSTRAINT XPDOKUMENTMAL PRIMARY KEY (dokumentmal_id)
);

CREATE INDEX XIF1DOKUMENTMAL ON DOKUMENTMAL
(brevpakke_id ASC);

CREATE UNIQUE INDEX XVDOKMAL ON DOKUMENTMAL
(brevpakke_id, malid);

CREATE TABLE DOKUMENTVARIANT (
  dokumentvariant_id NUMBER(19, 0)     NOT NULL,
  dokumentmal_id     NUMBER(19, 0),
  brevdata_id        NUMBER(19, 0),
  beskrivelse        VARCHAR2(255),
  er_redigert        CHAR              NOT NULL,
  godkjent_dato      TIMESTAMP         NOT NULL,
  godkjent_av        VARCHAR2(255) NOT NULL,
  godkjent_miljoe    VARCHAR2(10 CHAR) NOT NULL,
  endret_av          VARCHAR2(255),
  endret_dato        TIMESTAMP,
  opprettet_av       VARCHAR2(255) NOT NULL,
  opprettet_dato     TIMESTAMP         NOT NULL,
  versjon            NUMBER(19, 0)     NOT NULL,
  CONSTRAINT XPDOKUMENTVARIANT PRIMARY KEY (dokumentvariant_id)
);

CREATE INDEX XIF1DOKUMENTVARIANT ON DOKUMENTVARIANT
(dokumentmal_id ASC);

CREATE INDEX XIF2DOKUMENTVARIANT ON DOKUMENTVARIANT
(brevdata_id ASC);

CREATE TABLE FIL_INFO (
  fil_info_id        NUMBER(19, 0)     NOT NULL,
  dokumentvariant_id NUMBER(19, 0),
  fil                BLOB              NOT NULL,
  filnavn            VARCHAR2(255),
  filtype_kode       INTEGER           NOT NULL,
  endret_av          VARCHAR2(255),
  endret_dato        TIMESTAMP,
  opprettet_av       VARCHAR2(255) NOT NULL,
  opprettet_dato     TIMESTAMP         NOT NULL,
  versjon            NUMBER(19, 0)     NOT NULL,
  CONSTRAINT XPFILINFO PRIMARY KEY (fil_info_id)
);

CREATE INDEX XIF1FIL_INFO ON FIL_INFO
(dokumentvariant_id ASC);

ALTER TABLE BREVDATA
ADD CONSTRAINT FK_BREVDATA_DOKMAL
FOREIGN KEY (dokumentmal_id)
REFERENCES DOKUMENTMAL;

ALTER TABLE BREVPAKKE
ADD CONSTRAINT FK_BREVPAKKE_BREVPAKKE
FOREIGN KEY (forrige_brevpakke_id)
REFERENCES BREVPAKKE;

ALTER TABLE DOKUMENTMAL
ADD CONSTRAINT FK_DOKMAL_BREVPAKKE
FOREIGN KEY (brevpakke_id)
REFERENCES BREVPAKKE;

ALTER TABLE DOKUMENTVARIANT
ADD CONSTRAINT FK_DOKVAR_BREVDATA
FOREIGN KEY (brevdata_id)
REFERENCES BREVDATA;

ALTER TABLE DOKUMENTVARIANT
ADD CONSTRAINT FK_DOKVAR_DOKMAL
FOREIGN KEY (dokumentmal_id)
REFERENCES DOKUMENTMAL;

ALTER TABLE FIL_INFO
ADD CONSTRAINT FK_FIL_INFO_DOKVAR
FOREIGN KEY (dokumentvariant_id)
REFERENCES DOKUMENTVARIANT;

CREATE SEQUENCE BREVDATA_SEQ START WITH 1 INCREMENT BY 1 NOMAXVALUE NOCYCLE NOCACHE;

CREATE SEQUENCE BREVPAKKE_SEQ START WITH 1 INCREMENT BY 1 NOMAXVALUE NOCYCLE NOCACHE;

CREATE SEQUENCE DOKUMENTMAL_SEQ START WITH 1 INCREMENT BY 1 NOMAXVALUE NOCYCLE NOCACHE;

CREATE SEQUENCE DOKUMENTVARIANT_SEQ START WITH 1 INCREMENT BY 1 NOMAXVALUE NOCYCLE NOCACHE;

CREATE SEQUENCE FIL_INFO_SEQ START WITH 1 INCREMENT BY 1 NOMAXVALUE NOCYCLE NOCACHE;
