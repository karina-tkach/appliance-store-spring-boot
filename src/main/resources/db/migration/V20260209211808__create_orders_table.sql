CREATE TABLE orders (
                        id BIGSERIAL PRIMARY KEY,
                        order_date DATE NOT NULL,
                        total_amount NUMERIC(12,2) NOT NULL,
                        order_status VARCHAR(50),
                        user_id BIGINT NOT NULL,
                        shipment_info_id BIGINT NOT NULL,
                        payment_method VARCHAR(50),

                        CONSTRAINT fk_orders_user
                            FOREIGN KEY (user_id)
                                REFERENCES users(id)
                                ON DELETE CASCADE,

                        CONSTRAINT fk_orders_shipment
                            FOREIGN KEY (shipment_info_id)
                                REFERENCES shipment_details(id)
                                ON DELETE RESTRICT
);
