CREATE TABLE cart_rows (
                           id BIGSERIAL PRIMARY KEY,
                           cart_id BIGINT NOT NULL,
                           appliance_id BIGINT NOT NULL,
                           quantity INT NOT NULL,

                           CONSTRAINT fk_cart_rows_cart
                               FOREIGN KEY (cart_id)
                                   REFERENCES carts(id)
                                   ON DELETE CASCADE,

                           CONSTRAINT fk_cart_rows_appliance
                               FOREIGN KEY (appliance_id)
                                   REFERENCES appliances(id)
                                   ON DELETE CASCADE
);
