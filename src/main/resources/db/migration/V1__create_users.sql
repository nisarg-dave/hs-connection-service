CREATE TABLE users (
    id          VARCHAR(255) PRIMARY KEY,
    email       VARCHAR(320) NOT NULL,
    first_name  VARCHAR(100) NOT NULL,
    last_name   VARCHAR(100) NOT NULL,
    role        VARCHAR(20)  NOT NULL CHECK (role IN ('SEEKER', 'HUNTER'))
);

CREATE UNIQUE INDEX users_email_lower_uq ON users (LOWER(email));