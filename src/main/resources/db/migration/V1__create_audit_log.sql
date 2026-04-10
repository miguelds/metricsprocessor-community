CREATE TABLE audit_log (
                           id BIGSERIAL PRIMARY KEY,
                           timestamp TIMESTAMP NOT NULL,
                           username VARCHAR(255),
                           method VARCHAR(10) NOT NULL,
                           endpoint VARCHAR(500) NOT NULL,
                           status INT NOT NULL,
                           ip VARCHAR(50),
                           duration_ms BIGINT,
                           user_agent VARCHAR(500)
);

-- Índices recomendados para rendimiento
CREATE INDEX idx_audit_timestamp ON audit_log(timestamp);
CREATE INDEX idx_audit_username ON audit_log(username);
CREATE INDEX idx_audit_endpoint ON audit_log(endpoint);
