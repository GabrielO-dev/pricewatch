-- Sklepy, z których pobieramy ceny
CREATE TABLE stores (
                        id          NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                        name        VARCHAR2(100)  NOT NULL,
                        base_url    VARCHAR2(500)  NOT NULL,
                        created_at  TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
                        CONSTRAINT uq_stores_name UNIQUE (name)
);

-- Produkty obserwowane w konkretnym sklepie
CREATE TABLE products (
                          id          NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                          store_id    NUMBER         NOT NULL,
                          name        VARCHAR2(255)  NOT NULL,
                          url         VARCHAR2(1000) NOT NULL,
                          active      NUMBER(1) DEFAULT 1 NOT NULL CHECK (active IN (0, 1)),
                          created_at  TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
                          CONSTRAINT fk_products_store FOREIGN KEY (store_id) REFERENCES stores (id)
);

-- Oracle NIE tworzy automatycznie indeksów na kluczach obcych
CREATE INDEX ix_products_store ON products (store_id);