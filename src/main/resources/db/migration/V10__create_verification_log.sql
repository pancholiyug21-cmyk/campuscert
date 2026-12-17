CREATE TABLE verification_log (
                                  id              BIGSERIAL PRIMARY KEY,
                                  certificate_id  BIGINT      REFERENCES certificate(id) ON DELETE SET NULL,
                                  code_tried      VARCHAR(40) NOT NULL,
                                  result          VARCHAR(20) NOT NULL,
                                  verified_at     TIMESTAMP   NOT NULL DEFAULT NOW(),
                                  CONSTRAINT chk_verification_result CHECK (result IN ('genuine', 'revoked', 'not_found'))
);

CREATE INDEX idx_verification_certificate ON verification_log (certificate_id);