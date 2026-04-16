CREATE TABLE manufacturers (
                               id BIGSERIAL PRIMARY KEY,
                               name VARCHAR(255) NOT NULL UNIQUE
);

INSERT INTO manufacturers (name) VALUES
                                     ('Samsung'),
                                     ('Dell'),
                                     ('HP'),
                                     ('Apple'),
                                     ('Lenovo'),
                                     ('Acer'),
                                     ('AMD'),
                                     ('Asus'),
                                     ('Microsoft'),
                                     ('LG'),
                                     ('Sony'),
                                     ('Panasonic'),
                                     ('Toshiba'),
                                     ('Intel'),
                                     ('Nvidia'),
                                     ('IBM'),
                                     ('Cisco'),
                                     ('Huawei'),
                                     ('Xiaomi'),
                                     ('OnePlus');

