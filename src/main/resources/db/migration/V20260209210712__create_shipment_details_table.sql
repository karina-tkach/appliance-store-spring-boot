CREATE TABLE shipment_details (
                                  id BIGSERIAL PRIMARY KEY,

                                  first_name VARCHAR(255) NOT NULL,
                                  last_name VARCHAR(255) NOT NULL,
                                  phone_number VARCHAR(50) NOT NULL,
                                  city VARCHAR(100) NOT NULL,
                                  postal_code VARCHAR(50) NOT NULL,
                                  address VARCHAR(200) NOT NULL,

                                  user_id BIGINT NOT NULL,

                                  CONSTRAINT fk_shipment_details_user
                                      FOREIGN KEY (user_id)
                                          REFERENCES users(id)
                                          ON DELETE CASCADE
);

INSERT INTO shipment_details (
    first_name,
    last_name,
    phone_number,
    city,
    postal_code,
    address,
    user_id
) VALUES (
             'John',
             'Doe',
             '+380991234567',
             'Kyiv',
             '01001',
             'Main Street 10, Apt 5',
             2
         );
