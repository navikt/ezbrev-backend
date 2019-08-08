DROP SEQUENCE BESTILLING_SEQ;

CREATE TABLE BREVDATA_HISTORIKK (
  brevdata_historikk_id   NUMBER(19, 0)      NOT NULL,
  brevdata_id             NUMBER(19, 0),
  logisk_id               VARCHAR2(255 CHAR) NOT NULL,
  mal_versjon             VARCHAR2(255 CHAR) NOT NULL,
  brevdata_entity_versjon NUMBER(19, 0)      NOT NULL,
  xml_innhold             CLOB               NOT NULL,
  beskrivelse             VARCHAR2(255 CHAR) NOT NULL,
  endret_av               VARCHAR2(255 CHAR),
  endret_dato             TIMESTAMP,
  opprettet_av            VARCHAR2(255 CHAR) NOT NULL,
  opprettet_dato          TIMESTAMP          NOT NULL,
  versjon                 NUMBER(19, 0)      NOT NULL,
  CONSTRAINT XPBREVDHIST PRIMARY KEY (brevdata_historikk_id)
);

CREATE INDEX XIF1BREVHIST_BREVD ON BREVDATA_HISTORIKK
(brevdata_id ASC);

CREATE SEQUENCE BREVDATA_HISTORIKK_SEQ START WITH 1 INCREMENT BY 1 NOMAXVALUE NOCYCLE NOCACHE;
