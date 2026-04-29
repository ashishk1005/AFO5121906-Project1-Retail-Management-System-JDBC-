-- =====================================================================
-- Multi-Branch Retail Management System  ::  Schema (MySQL 8 / MariaDB)
-- =====================================================================
-- Run:  mysql -u root -p < schema.sql
-- =====================================================================

DROP DATABASE IF EXISTS retail_db;
CREATE DATABASE retail_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE retail_db;

-- ---------------------------------------------------------------------
-- Branches
-- ---------------------------------------------------------------------
CREATE TABLE branches (
    branch_id     INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL UNIQUE,
    location      VARCHAR(150) NOT NULL,
    phone         VARCHAR(20),
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Users (role-based access: ADMIN / MANAGER / STAFF)
-- ---------------------------------------------------------------------
CREATE TABLE users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(60) NOT NULL UNIQUE,
    password      VARCHAR(255) NOT NULL,             -- store hashed in production
    full_name     VARCHAR(120) NOT NULL,
    role          ENUM('ADMIN','MANAGER','STAFF') NOT NULL,
    branch_id     INT NULL,                          -- NULL for ADMIN
    active        BOOLEAN DEFAULT TRUE,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_users_branch FOREIGN KEY (branch_id)
        REFERENCES branches(branch_id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE INDEX idx_users_role   ON users(role);
CREATE INDEX idx_users_branch ON users(branch_id);

-- ---------------------------------------------------------------------
-- Employees (per branch HR record; can be linked to a user)
-- ---------------------------------------------------------------------
CREATE TABLE employees (
    employee_id   INT AUTO_INCREMENT PRIMARY KEY,
    branch_id     INT NOT NULL,
    user_id       INT NULL,
    name          VARCHAR(120) NOT NULL,
    role          VARCHAR(60)  NOT NULL,             -- Cashier, Manager, etc.
    salary        DECIMAL(12,2) DEFAULT 0,
    hired_on      DATE,
    CONSTRAINT fk_emp_branch FOREIGN KEY (branch_id)
        REFERENCES branches(branch_id) ON DELETE CASCADE,
    CONSTRAINT fk_emp_user FOREIGN KEY (user_id)
        REFERENCES users(user_id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE INDEX idx_emp_branch ON employees(branch_id);

-- ---------------------------------------------------------------------
-- Products (catalog is global; pricing is global)
-- ---------------------------------------------------------------------
CREATE TABLE products (
    product_id    INT AUTO_INCREMENT PRIMARY KEY,
    sku           VARCHAR(40) NOT NULL UNIQUE,
    name          VARCHAR(150) NOT NULL,
    category      VARCHAR(80),
    price         DECIMAL(12,2) NOT NULL CHECK (price >= 0),
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE INDEX idx_products_category ON products(category);
CREATE INDEX idx_products_name     ON products(name);

-- ---------------------------------------------------------------------
-- Inventory (one row per branch+product)
-- ---------------------------------------------------------------------
CREATE TABLE inventory (
    branch_id     INT NOT NULL,
    product_id    INT NOT NULL,
    quantity      INT NOT NULL DEFAULT 0 CHECK (quantity >= 0),
    updated_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (branch_id, product_id),
    CONSTRAINT fk_inv_branch  FOREIGN KEY (branch_id)
        REFERENCES branches(branch_id) ON DELETE CASCADE,
    CONSTRAINT fk_inv_product FOREIGN KEY (product_id)
        REFERENCES products(product_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_inv_product ON inventory(product_id);

-- ---------------------------------------------------------------------
-- Sales / Bills
-- ---------------------------------------------------------------------
CREATE TABLE sales (
    sale_id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    branch_id     INT NOT NULL,
    user_id       INT NULL,                          -- cashier
    sale_date     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_amount  DECIMAL(14,2) NOT NULL DEFAULT 0,
    CONSTRAINT fk_sales_branch FOREIGN KEY (branch_id)
        REFERENCES branches(branch_id) ON DELETE CASCADE,
    CONSTRAINT fk_sales_user   FOREIGN KEY (user_id)
        REFERENCES users(user_id)   ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE INDEX idx_sales_branch_date ON sales(branch_id, sale_date);

CREATE TABLE sale_items (
    sale_item_id  BIGINT AUTO_INCREMENT PRIMARY KEY,
    sale_id       BIGINT NOT NULL,
    product_id    INT NOT NULL,
    quantity      INT NOT NULL CHECK (quantity > 0),
    unit_price    DECIMAL(12,2) NOT NULL,
    line_total    DECIMAL(14,2) AS (quantity * unit_price) STORED,
    CONSTRAINT fk_si_sale    FOREIGN KEY (sale_id)
        REFERENCES sales(sale_id)    ON DELETE CASCADE,
    CONSTRAINT fk_si_product FOREIGN KEY (product_id)
        REFERENCES products(product_id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE INDEX idx_si_sale ON sale_items(sale_id);

-- ---------------------------------------------------------------------
-- Stock Transfers between branches (audit trail)
-- ---------------------------------------------------------------------
CREATE TABLE stock_transfers (
    transfer_id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    from_branch_id   INT NOT NULL,
    to_branch_id     INT NOT NULL,
    product_id       INT NOT NULL,
    quantity         INT NOT NULL CHECK (quantity > 0),
    transferred_by   INT NULL,
    transferred_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    notes            VARCHAR(255),
    CONSTRAINT fk_tr_from FOREIGN KEY (from_branch_id)
        REFERENCES branches(branch_id) ON DELETE CASCADE,
    CONSTRAINT fk_tr_to   FOREIGN KEY (to_branch_id)
        REFERENCES branches(branch_id) ON DELETE CASCADE,
    CONSTRAINT fk_tr_prod FOREIGN KEY (product_id)
        REFERENCES products(product_id) ON DELETE RESTRICT,
    CONSTRAINT fk_tr_user FOREIGN KEY (transferred_by)
        REFERENCES users(user_id) ON DELETE SET NULL,
    CONSTRAINT chk_tr_diff CHECK (from_branch_id <> to_branch_id)
) ENGINE=InnoDB;

CREATE INDEX idx_tr_from ON stock_transfers(from_branch_id);
CREATE INDEX idx_tr_to   ON stock_transfers(to_branch_id);

-- ---------------------------------------------------------------------
-- Seed data
-- ---------------------------------------------------------------------
INSERT INTO branches (name, location, phone) VALUES
 ('Downtown',  'MG Road, Bengaluru', '080-1111111'),
 ('Westside',  'Andheri, Mumbai',    '022-2222222'),
 ('Northgate', 'Sector 18, Noida',   '011-3333333');

-- default admin (username: admin / password: admin123)
INSERT INTO users (username, password, full_name, role, branch_id) VALUES
 ('admin',    'admin123',    'System Administrator', 'ADMIN',   NULL),
 ('mgr_blr',  'manager123',  'Bengaluru Manager',    'MANAGER', 1),
 ('mgr_mum',  'manager123',  'Mumbai Manager',       'MANAGER', 2),
 ('staff_blr','staff123',    'Bengaluru Cashier',    'STAFF',   1);

INSERT INTO products (sku, name, category, price) VALUES
 ('SKU-001', 'Basmati Rice 5kg',    'Grocery',     699.00),
 ('SKU-002', 'Sunflower Oil 1L',    'Grocery',     159.50),
 ('SKU-003', 'Toothpaste 150g',     'Personal',     95.00),
 ('SKU-004', 'Notebook A5',         'Stationery',   60.00),
 ('SKU-005', 'Bluetooth Earbuds',   'Electronics',1499.00),
 ('SKU-006', 'LED Bulb 9W',         'Electronics', 120.00);

INSERT INTO inventory (branch_id, product_id, quantity) VALUES
 (1,1,120),(1,2, 80),(1,3,200),(1,4,300),(1,5, 25),(1,6,150),
 (2,1, 90),(2,2,110),(2,3,180),(2,4,260),(2,5, 40),(2,6,130),
 (3,1, 60),(3,2, 70),(3,3,140),(3,4,220),(3,5, 15),(3,6,100);

INSERT INTO employees (branch_id, user_id, name, role, salary, hired_on) VALUES
 (1, 2, 'Bengaluru Manager', 'Manager', 65000.00, '2023-01-15'),
 (1, 4, 'Bengaluru Cashier', 'Cashier', 22000.00, '2024-03-10'),
 (2, 3, 'Mumbai Manager',    'Manager', 70000.00, '2022-09-01');
