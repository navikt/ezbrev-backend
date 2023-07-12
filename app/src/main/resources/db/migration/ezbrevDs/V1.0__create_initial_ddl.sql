CREATE TABLE bestilling (
  bestilling_id  NUMBER(19)    NOT NULL,
  environment    VARCHAR2(3)   NOT NULL,
  systemid       VARCHAR2(4)   NOT NULL,
  brevreferanse  VARCHAR2(50)  NULL,
  dokreferanse   VARCHAR2(50)  NULL,
  brevmal        VARCHAR2(50)  NOT NULL,
  variant_name   VARCHAR2(150) NOT NULL,
  language       VARCHAR2(4)   NOT NULL,
  xml_contents   CLOB          NOT NULL,
  bulk_name      VARCHAR2(150) NOT NULL,
  batch_number   INT           NULL,
  mimetype       VARCHAR2(50)  NULL,
  token          VARCHAR2(50)  NULL,
  document       BLOB          NULL,
  rediger        CHAR          NULL,
  metawrite_url  VARCHAR2(100) NULL,
  opprettet_dato TIMESTAMP     NOT NULL,
  opprettet_av   VARCHAR2(50)  NOT NULL,
  endret_dato    TIMESTAMP     NULL,
  endret_av      VARCHAR2(50)  NULL,
  versjon        NUMBER(9)     NOT NULL
);

CREATE UNIQUE INDEX XPKBESTILLING ON BESTILLING
(bestilling_id ASC);

ALTER TABLE BESTILLING
ADD CONSTRAINT XPKBESTILLING PRIMARY KEY (bestilling_id);

CREATE SEQUENCE BESTILLING_SEQ START WITH 1 INCREMENT BY 1 NOMAXVALUE NOCYCLE NOCACHE;
