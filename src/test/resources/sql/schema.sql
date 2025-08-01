CREATE TABLE IF NOT EXISTS test_hoge
(
    surrogate_id     BIGINT AUTO_INCREMENT,
    id               VARCHAR(64) NOT NULL,
    name             VARCHAR(64) NOT NULL,
    removed          BOOLEAN,
    created_dtm      DATETIME DEFAULT CURRENT_TIMESTAMP,
    modified_dtm     DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (surrogate_id),
    CONSTRAINT test_hoge_id_unique UNIQUE (id)
    );