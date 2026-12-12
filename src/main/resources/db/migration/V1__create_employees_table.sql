CREATE TABLE employees (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    first_name         VARCHAR(50)  NOT NULL,
    middle_name        VARCHAR(50),
    paternal_last_name VARCHAR(50)  NOT NULL,
    maternal_last_name VARCHAR(50),
    age                INT          NOT NULL,
    gender             VARCHAR(10)  NOT NULL,
    birth_date         DATE         NOT NULL,
    job_title          VARCHAR(100) NOT NULL,
    registration_date  DATETIME(6)  NOT NULL,
    active             BOOLEAN      NOT NULL,
    CONSTRAINT pk_employees PRIMARY KEY (id)
);

CREATE INDEX idx_employees_first_name ON employees (first_name);
CREATE INDEX idx_employees_paternal_last_name ON employees (paternal_last_name);
