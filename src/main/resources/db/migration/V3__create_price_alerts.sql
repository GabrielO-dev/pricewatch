CREATE TABLE price_alerts (
                              id            NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                              product_id    NUMBER         NOT NULL,
                              target_price  NUMBER(10, 2)  NOT NULL,
                              status        VARCHAR2(20)   DEFAULT 'ACTIVE' NOT NULL,
                              triggered_at  TIMESTAMP,
                              created_at    TIMESTAMP      DEFAULT SYSTIMESTAMP NOT NULL,
                              CONSTRAINT fk_price_alerts_product FOREIGN KEY (product_id) REFERENCES products (id),
                              CONSTRAINT ck_price_alerts_target_price CHECK (target_price > 0),
                              CONSTRAINT ck_price_alerts_status CHECK (status IN ('ACTIVE', 'TRIGGERED', 'CANCELLED'))
);

CREATE INDEX ix_price_alerts_product_status ON price_alerts (product_id, status);