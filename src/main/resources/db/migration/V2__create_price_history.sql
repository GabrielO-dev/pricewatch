-- One row = one price check of a product
CREATE TABLE price_history (
                               id          NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                               product_id  NUMBER        NOT NULL,
                               price       NUMBER(10, 2) NOT NULL,
                               currency    VARCHAR2(3) DEFAULT 'PLN' NOT NULL,
                               checked_at  TIMESTAMP     NOT NULL,
                               CONSTRAINT fk_price_history_product FOREIGN KEY (product_id) REFERENCES products (id),
                               CONSTRAINT ck_price_history_price_positive CHECK (price > 0)
);

-- Most common query: price history of one product ordered by time
CREATE INDEX ix_price_history_product_time ON price_history (product_id, checked_at);