CREATE TABLE IF NOT EXISTS books (
    id           UUID PRIMARY KEY,
    title        VARCHAR(100) NOT NULL,
    author       VARCHAR(50)  NOT NULL,
    description  VARCHAR(255),
    genre        VARCHAR(30)  NOT NULL,
    publish_year INT          NOT NULL,
    created_at   TIMESTAMP    NOT NULL,
    updated_at   TIMESTAMP    NOT NULL
);