CREATE DATABASE IF NOT EXISTS vehicle_inventory
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE vehicle_inventory;

CREATE TABLE brands (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(80) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_brands_name UNIQUE (name)
);

CREATE TABLE vehicle_models (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    brand_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_model_name_brand UNIQUE (name, brand_id),
    CONSTRAINT fk_model_brand FOREIGN KEY (brand_id) REFERENCES brands (id)
);

CREATE TABLE vehicles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    model_id BIGINT NOT NULL,
    manufacture_year INT NOT NULL,
    color VARCHAR(40) NOT NULL,
    price DECIMAL(12, 2) NOT NULL,
    mileage BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_vehicle_model (model_id),
    INDEX idx_vehicle_year (manufacture_year),
    INDEX idx_vehicle_price (price),
    INDEX idx_vehicle_status (status),
    CONSTRAINT fk_vehicle_model FOREIGN KEY (model_id) REFERENCES vehicle_models (id),
    CONSTRAINT chk_vehicle_price CHECK (price > 0),
    CONSTRAINT chk_vehicle_mileage CHECK (mileage >= 0),
    CONSTRAINT chk_vehicle_status CHECK (status IN ('AVAILABLE', 'RESERVED', 'SOLD', 'DISCONTINUED'))
);
