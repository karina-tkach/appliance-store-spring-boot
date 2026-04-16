CREATE TABLE order_items (
                             id BIGSERIAL PRIMARY KEY,
                             order_id BIGINT NOT NULL,
                             appliance_id BIGINT NOT NULL,
                             quantity INT NOT NULL,

                             CONSTRAINT fk_order_items_order
                                 FOREIGN KEY (order_id)
                                     REFERENCES orders(id)
                                     ON DELETE CASCADE,

                             CONSTRAINT fk_order_items_appliance
                                 FOREIGN KEY (appliance_id)
                                     REFERENCES appliances(id)
                                     ON DELETE RESTRICT
);
