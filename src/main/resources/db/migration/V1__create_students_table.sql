CREATE TABLE students (
                          registration_number   VARCHAR(8) PRIMARY KEY,
                          math                  NUMERIC(4,2),
                          literature            NUMERIC(4,2),
                          foreign_language      NUMERIC(4,2),
                          physics               NUMERIC(4,2),
                          chemistry             NUMERIC(4,2),
                          biology               NUMERIC(4,2),
                          history               NUMERIC(4,2),
                          geography             NUMERIC(4,2),
                          civic_education       NUMERIC(4,2),
                          foreign_language_code VARCHAR(2),

                          CONSTRAINT chk_registration_number CHECK (registration_number ~ '^[0-9]{8}$'),
    -- NULL (subject not taken) passes a CHECK, so this only rejects real out-of-range values
    CONSTRAINT chk_scores_range CHECK (
        math BETWEEN 0 AND 10 AND literature BETWEEN 0 AND 10 AND
        foreign_language BETWEEN 0 AND 10 AND physics BETWEEN 0 AND 10 AND
        chemistry BETWEEN 0 AND 10 AND biology BETWEEN 0 AND 10 AND
        history BETWEEN 0 AND 10 AND geography BETWEEN 0 AND 10 AND
        civic_education BETWEEN 0 AND 10
    )
);