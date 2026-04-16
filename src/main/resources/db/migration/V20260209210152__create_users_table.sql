CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       name VARCHAR(255) NOT NULL,
                       email VARCHAR(255) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       role VARCHAR(50) NOT NULL
);

INSERT INTO users (name, email, password, role) VALUES ('Venus','admin@gmail.com','$2a$12$N4lW9rmM8mKjxJpV8B2TuO7hTayasELVLHmE2MIp15D7qXI1BBb0a','ROLE_ADMIN');
INSERT INTO users (name, email, password, role) VALUES ('Mercury','helloworld18901@gmail.com','$2a$12$N4lW9rmM8mKjxJpV8B2TuO7hTayasELVLHmE2MIp15D7qXI1BBb0a','ROLE_CLIENT');
INSERT INTO users (name, email, password, role) VALUES ('Uranus','employee@gmail.com','$2a$12$N4lW9rmM8mKjxJpV8B2TuO7hTayasELVLHmE2MIp15D7qXI1BBb0a','ROLE_EMPLOYEE');
