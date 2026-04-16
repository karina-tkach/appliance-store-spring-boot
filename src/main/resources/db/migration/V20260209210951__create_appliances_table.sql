CREATE TABLE appliances (
                            id BIGSERIAL PRIMARY KEY,
                            name VARCHAR(255) NOT NULL,
                            category VARCHAR(50) NOT NULL,
                            model_code VARCHAR(255) NOT NULL,
                            manufacturer_id BIGINT NOT NULL,
                            power_type VARCHAR(50) NOT NULL,
                            characteristic VARCHAR(255) NOT NULL,
                            description VARCHAR(600) NOT NULL,
                            image_url VARCHAR(255) NOT NULL,
                            power INT NOT NULL,
                            price NUMERIC(12, 2) NOT NULL,
                            quantity_available INT NOT NULL,

                            CONSTRAINT fk_appliances_manufacturer
                                FOREIGN KEY (manufacturer_id)
                                    REFERENCES manufacturers(id)
                                    ON DELETE RESTRICT
);

INSERT INTO appliances
(name, category, model_code, manufacturer_id, power_type, characteristic, description, image_url, power, price, quantity_available)
VALUES
    ('Smart Refrigerator', 'BIG', 'RF-SAM-900', 1, 'AC220', 'No Frost, Wi-Fi', 'Large smart refrigerator with energy saving mode.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 250, 1899.99, 20),

    ('Microwave Oven', 'SMALL', 'MW-LG-120', 2, 'AC220', 'Grill, Timer', 'Compact microwave oven with grill function.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 800, 199.99, 50),

    ('Dishwasher Pro', 'BIG', 'DW-BOS-450', 3, 'AC220', 'Eco Wash', 'Quiet dishwasher with multiple washing programs.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 1800, 899.00, 15),

    ('Electric Kettle', 'SMALL', 'KT-PH-100', 4, 'AC220', 'Auto Shutoff', 'Fast boiling electric kettle.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 2200, 59.99, 50),

    ('Vacuum Cleaner', 'MEDIUM', 'VC-SAM-300', 1, 'AC220', 'Cyclone Filter', 'Powerful vacuum cleaner with HEPA filter.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 1400, 249.99, 40),

    ('Air Conditioner', 'BIG', 'AC-LG-9000', 2, 'AC220', 'Inverter', 'Energy-efficient air conditioner.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 3200, 1499.00, 20),

    ('Coffee Machine', 'SMALL', 'CF-DEL-50', 5, 'AC220', 'Espresso', 'Compact espresso coffee machine.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 1100, 399.99, 10),

    ('Washing Machine', 'BIG', 'WM-BOS-700', 3, 'AC220', '8kg Load', 'Front load washing machine.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 2100, 999.99, 20),

    ('Hair Dryer', 'SMALL', 'HD-REM-20', 6, 'AC110', 'Ion Technology', 'Lightweight hair dryer.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 1800, 49.99, 15),

    ('Electric Scooter', 'MEDIUM', 'SC-XIA-450', 6, 'ACCUMULATOR', 'Foldable', 'Urban electric scooter with long range.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 500, 699.00, 5),

    ('Smart TV 55"', 'BIG', 'TV-SAM-55U', 1, 'AC220', '4K UHD', 'Ultra HD Smart TV.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 180, 799.99, 10),

    ('Blender', 'SMALL', 'BL-PH-80', 4, 'AC220', 'Turbo Mode', 'Kitchen blender with glass bowl.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 600, 89.99, 25),

    ('Air Fryer', 'MEDIUM', 'AF-XIA-300', 6, 'AC220', 'Oil-Free', 'Healthy air fryer.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 1700, 149.99, 20),

    ('Laptop Charger', 'SMALL', 'CH-DEL-65', 5, 'AC110', 'Fast Charge', '65W laptop charger.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 65, 39.99, 10),

    ('Smart Watch', 'SMALL', 'SW-APP-9', 4, 'ACCUMULATOR', 'Heart Rate', 'Fitness smart watch.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 10, 299.99, 15),

    ('Robot Vacuum', 'MEDIUM', 'RV-SAM-600', 1, 'ACCUMULATOR', 'Auto Mapping', 'Smart robot vacuum cleaner.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 120, 499.99, 25),

    ('Desktop PC', 'BIG', 'PC-HP-800', 5, 'AC220', 'Office Use', 'Business desktop computer.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 500, 1099.99, 30),

    ('Monitor 27"', 'MEDIUM', 'MN-DEL-27Q', 5, 'AC220', 'QHD', '27-inch QHD monitor.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 90, 349.99, 10),

    ('Gaming Console', 'MEDIUM', 'GC-SON-5', 2, 'AC220', 'Next Gen', 'Next-generation gaming console.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 200, 499.99, 20),

    ('Printer', 'MEDIUM', 'PR-HP-400', 5, 'AC220', 'Laser', 'Fast laser printer.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 600, 279.99, 15),

    ('Smart Speaker', 'SMALL', 'SP-GOO-2', 6, 'AC110', 'Voice Control', 'Smart speaker with assistant.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 15, 129.99, 25),

    ('Tablet', 'SMALL', 'TB-APP-11', 4, 'ACCUMULATOR', 'Wi-Fi', '11-inch tablet.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 18, 599.99, 20),

    ('Power Bank', 'SMALL', 'PB-XIA-20K', 6, 'ACCUMULATOR', '20000mAh', 'High-capacity power bank.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 20, 59.99, 15),

    ('Induction Cooker', 'MEDIUM', 'IC-PH-210', 4, 'AC220', 'Touch Control', 'Portable induction cooker.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 2100, 129.99, 10),

    ('Smart Doorbell', 'SMALL', 'DB-RIN-3', 2, 'ACCUMULATOR', 'Camera', 'Video smart doorbell.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 8, 199.99, 5),

    ('Soundbar', 'MEDIUM', 'SB-LG-500', 2, 'AC220', 'Dolby Audio', 'High-quality soundbar.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 300, 399.99, 15),

    ('Ceiling Fan', 'BIG', 'CF-PH-90', 4, 'AC220', 'Remote Control', 'Energy-efficient ceiling fan.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 90, 149.99, 20),

    ('Dehumidifier', 'MEDIUM', 'DH-SAM-30', 1, 'AC220', 'Silent Mode', 'Home dehumidifier.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 650, 329.99, 25),

    ('Water Heater', 'BIG', 'WH-BOS-100', 3, 'AC220', 'Instant Heat', 'Electric water heater.', 'https://appliances-store-bucket.s3.eu-north-1.amazonaws.com/products/default.jpg', 3000, 699.99, 30);
