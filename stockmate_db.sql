CREATE DATABASE IF NOT EXISTS stockmate_db;
USE stockmate_db;

CREATE TABLE IF NOT EXISTS products (
    product_id INT PRIMARY KEY,
    product_name VARCHAR(150) NOT NULL,
    category VARCHAR(100) NOT NULL,
    quantity INT NOT NULL,
    purchase_price DOUBLE NOT NULL,
    selling_price DOUBLE NOT NULL,
    supplier_name VARCHAR(150) NOT NULL
);
