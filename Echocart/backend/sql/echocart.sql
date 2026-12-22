CREATE DATABASE IF NOT EXISTS echocart;
USE echocart;

-- These columns match the Java backend's SELECT query.
CREATE TABLE IF NOT EXISTS electronics (
    product_id INT PRIMARY KEY AUTO_INCREMENT,
    product_name VARCHAR(150) NOT NULL,
    brand VARCHAR(100),
    price DECIMAL(10, 2) NOT NULL
);

CREATE TABLE IF NOT EXISTS fashion (
    product_id INT PRIMARY KEY AUTO_INCREMENT,
    product_name VARCHAR(150) NOT NULL,
    brand VARCHAR(100),
    price DECIMAL(10, 2) NOT NULL
);

CREATE TABLE IF NOT EXISTS accessories (
    product_id INT PRIMARY KEY AUTO_INCREMENT,
    product_name VARCHAR(150) NOT NULL,
    brand VARCHAR(100),
    price DECIMAL(10, 2) NOT NULL
);

CREATE TABLE IF NOT EXISTS groceries (
    product_id INT PRIMARY KEY AUTO_INCREMENT,
    product_name VARCHAR(150) NOT NULL,
    brand VARCHAR(100),
    price DECIMAL(10, 2) NOT NULL
);

-- Add your own products, for example:
-- INSERT INTO electronics (product_name, brand, price)
-- VALUES ('Laptop', 'Example Brand', 55000.00);
