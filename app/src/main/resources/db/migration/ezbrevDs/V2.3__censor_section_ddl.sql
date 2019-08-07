CREATE TABLE CENSOR_SECTION (
  censor_section_id NUMBER(19, 0)     NOT NULL,
  x_start           NUMBER(10, 0)     NOT NULL,
  x_slutt           NUMBER(10, 0)     NOT NULL,
  y_start           NUMBER(10, 0)     NOT NULL,
  y_slutt           NUMBER(10, 0)     NOT NULL,
  sidenr            NUMBER(10, 0)     NOT NULL,
  dokumentmal_id    NUMBER(19, 0)     NOT NULL,
  endret_av         VARCHAR2(255),
  endret_dato       TIMESTAMP,
  opprettet_av      VARCHAR2(255) NOT NULL,
  opprettet_dato    TIMESTAMP         NOT NULL,
  versjon           NUMBER(19, 0)     NOT NULL,
  CONSTRAINT XPCENSOR_SECTION PRIMARY KEY (censor_section_id)
);

ALTER TABLE CENSOR_SECTION
    ADD CONSTRAINT FK_CENSEC_DOKMAL
        FOREIGN KEY (dokumentmal_id)
            REFERENCES DOKUMENTMAL;

CREATE SEQUENCE CENSOR_SECTION_SEQ START WITH 1 INCREMENT BY 1 NOMAXVALUE NOCYCLE NOCACHE;

