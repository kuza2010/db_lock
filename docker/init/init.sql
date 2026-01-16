CREATE TABLE contract (
    id           BIGSERIAL PRIMARY KEY,
    contract_no  VARCHAR(50) NOT NULL,
    customer     VARCHAR(100) NOT NULL,
    amount       NUMERIC(12,2) NOT NULL,
    status       VARCHAR(20) NOT NULL,
    created_at   TIMESTAMP NOT NULL DEFAULT now()
);

INSERT INTO contract (contract_no, customer, amount, status, created_at)
SELECT
    'CTR-' || lpad(gs::text, 6, '0'),
    'Customer ' || (gs % 1000),
    round((random() * 10000 + 100)::numeric, 2),
    CASE
        WHEN gs % 3 = 0 THEN 'ACTIVE'
        WHEN gs % 3 = 1 THEN 'PENDING'
        ELSE 'CLOSED'
    END,
    now() - (gs || ' minutes')::interval
FROM generate_series(1, 50000) gs;

CREATE INDEX idx_contract_contract_no ON contract (contract_no);
CREATE INDEX idx_contract_status ON contract (status);
CREATE INDEX idx_contract_created_at ON contract (created_at);


CREATE TABLE processed_contract (
    id           BIGSERIAL PRIMARY KEY,
    contract_id  BIGINT NOT NULL,
    status       VARCHAR(50) NOT NULL,

    CONSTRAINT fk_processed_contract_contract
        FOREIGN KEY (contract_id)
        REFERENCES contract (id)
);
