

CREATE TABLE IF NOT EXISTS point_checks (
    id SERIAL PRIMARY KEY,
    x DECIMAL NOT NULL,
    y DECIMAL NOT NULL,
    r DECIMAL NOT NULL,
    hit BOOLEAN NOT NULL,
    check_time TIMESTAMP NOT NULL,
    session_id VARCHAR(255) NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_session_id ON point_checks(session_id);

CREATE INDEX IF NOT EXISTS idx_check_time ON point_checks(check_time DESC);

