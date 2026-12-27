-- QR Restaurant ordering system: full schema (MySQL 8). Money columns are DECIMAL(12,2).
CREATE TABLE owners (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  email VARCHAR(190) NOT NULL,
  password_hash VARCHAR(100) NOT NULL,
  full_name VARCHAR(120) NOT NULL,
  phone VARCHAR(20),
  role VARCHAR(30) NOT NULL DEFAULT 'RESTAURANT_OWNER',
  active TINYINT(1) NOT NULL DEFAULT 1,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  CONSTRAINT uq_owners_email UNIQUE (email)
) ENGINE=InnoDB;

CREATE TABLE restaurants (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  owner_id BIGINT NOT NULL,
  name VARCHAR(150) NOT NULL,
  slug VARCHAR(120) NOT NULL,
  description VARCHAR(1000),
  logo_url VARCHAR(500),
  address VARCHAR(300),
  phone VARCHAR(20),
  currency CHAR(3) NOT NULL DEFAULT 'INR',
  tax_percent DECIMAL(5,2) NOT NULL DEFAULT 5.00,
  active TINYINT(1) NOT NULL DEFAULT 1,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  CONSTRAINT uq_restaurants_slug UNIQUE (slug),
  CONSTRAINT fk_restaurants_owner FOREIGN KEY (owner_id) REFERENCES owners(id)
) ENGINE=InnoDB;
CREATE INDEX idx_restaurants_owner ON restaurants(owner_id);

CREATE TABLE restaurant_tables (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  restaurant_id BIGINT NOT NULL,
  table_number VARCHAR(20) NOT NULL,
  qr_identifier VARCHAR(64) NOT NULL,
  active TINYINT(1) NOT NULL DEFAULT 1,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  CONSTRAINT uq_table_number UNIQUE (restaurant_id, table_number),
  CONSTRAINT uq_table_qr UNIQUE (qr_identifier),
  CONSTRAINT fk_tables_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants(id)
) ENGINE=InnoDB;

CREATE TABLE staff (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  restaurant_id BIGINT NOT NULL,
  email VARCHAR(190) NOT NULL,
  password_hash VARCHAR(100) NOT NULL,
  full_name VARCHAR(120) NOT NULL,
  role VARCHAR(30) NOT NULL,
  active TINYINT(1) NOT NULL DEFAULT 1,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  CONSTRAINT uq_staff_email UNIQUE (email),
  CONSTRAINT fk_staff_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants(id)
) ENGINE=InnoDB;

CREATE TABLE menu_categories (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  restaurant_id BIGINT NOT NULL,
  name VARCHAR(100) NOT NULL,
  sort_order INT NOT NULL DEFAULT 0,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  CONSTRAINT uq_category_name UNIQUE (restaurant_id, name),
  CONSTRAINT fk_categories_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants(id)
) ENGINE=InnoDB;

CREATE TABLE menu_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  restaurant_id BIGINT NOT NULL,
  category_id BIGINT,
  name VARCHAR(150) NOT NULL,
  description VARCHAR(1000),
  price DECIMAL(12,2) NOT NULL,
  veg TINYINT(1) NOT NULL DEFAULT 1,
  image_url VARCHAR(500),
  available TINYINT(1) NOT NULL DEFAULT 1,
  deleted TINYINT(1) NOT NULL DEFAULT 0,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  CONSTRAINT chk_item_price CHECK (price >= 0),
  CONSTRAINT fk_items_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants(id),
  CONSTRAINT fk_items_category FOREIGN KEY (category_id) REFERENCES menu_categories(id) ON DELETE SET NULL
) ENGINE=InnoDB;
CREATE INDEX idx_items_restaurant ON menu_items(restaurant_id, deleted, available);

CREATE TABLE customer_sessions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  session_token_hash CHAR(64) NOT NULL,
  restaurant_id BIGINT NOT NULL,
  table_id BIGINT NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  expires_at DATETIME(6) NOT NULL,
  CONSTRAINT uq_session_token UNIQUE (session_token_hash),
  CONSTRAINT fk_sessions_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants(id),
  CONSTRAINT fk_sessions_table FOREIGN KEY (table_id) REFERENCES restaurant_tables(id)
) ENGINE=InnoDB;
CREATE INDEX idx_sessions_table ON customer_sessions(table_id, status);

CREATE TABLE orders (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_number VARCHAR(30) NOT NULL,
  restaurant_id BIGINT NOT NULL,
  table_id BIGINT NOT NULL,
  customer_session_id BIGINT NOT NULL,
  customer_name VARCHAR(120),
  customer_phone VARCHAR(20),
  order_type VARCHAR(20) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'PLACED',
  subtotal DECIMAL(12,2) NOT NULL,
  tax_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
  discount_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
  total_amount DECIMAL(12,2) NOT NULL,
  payment_status VARCHAR(20) NOT NULL DEFAULT 'UNPAID',
  special_instructions VARCHAR(500),
  invoice_number VARCHAR(40),
  version BIGINT NOT NULL DEFAULT 0,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  CONSTRAINT uq_order_number UNIQUE (restaurant_id, order_number),
  CONSTRAINT fk_orders_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants(id),
  CONSTRAINT fk_orders_table FOREIGN KEY (table_id) REFERENCES restaurant_tables(id),
  CONSTRAINT fk_orders_session FOREIGN KEY (customer_session_id) REFERENCES customer_sessions(id)
) ENGINE=InnoDB;
CREATE INDEX idx_orders_restaurant_status ON orders(restaurant_id, status, created_at);
CREATE INDEX idx_orders_table ON orders(table_id, payment_status);
CREATE INDEX idx_orders_session ON orders(customer_session_id);

CREATE TABLE order_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id BIGINT NOT NULL,
  menu_item_id BIGINT,
  item_name_snapshot VARCHAR(150) NOT NULL,
  quantity INT NOT NULL,
  price_at_order DECIMAL(12,2) NOT NULL,
  subtotal DECIMAL(12,2) NOT NULL,
  special_instructions VARCHAR(300),
  CONSTRAINT chk_qty CHECK (quantity > 0),
  CONSTRAINT fk_oi_order FOREIGN KEY (order_id) REFERENCES orders(id),
  CONSTRAINT fk_oi_item FOREIGN KEY (menu_item_id) REFERENCES menu_items(id) ON DELETE SET NULL
) ENGINE=InnoDB;
CREATE INDEX idx_oi_order ON order_items(order_id);

CREATE TABLE payments (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id BIGINT NOT NULL,
  payment_method VARCHAR(20) NOT NULL,
  gateway_order_id VARCHAR(80),
  transaction_id VARCHAR(80),
  idempotency_key VARCHAR(80),
  amount DECIMAL(12,2) NOT NULL,
  currency CHAR(3) NOT NULL DEFAULT 'INR',
  payment_status VARCHAR(20) NOT NULL,
  failure_reason VARCHAR(300),
  paid_at DATETIME(6),
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  CONSTRAINT uq_payment_txn UNIQUE (transaction_id),
  CONSTRAINT uq_payment_idem UNIQUE (idempotency_key),
  CONSTRAINT fk_payments_order FOREIGN KEY (order_id) REFERENCES orders(id)
) ENGINE=InnoDB;
CREATE INDEX idx_payments_order ON payments(order_id, payment_status);

CREATE TABLE combined_bills (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  restaurant_id BIGINT NOT NULL,
  table_id BIGINT NOT NULL,
  requested_by_session_id BIGINT,
  combined_invoice_number VARCHAR(40) NOT NULL,
  status VARCHAR(20) NOT NULL,
  subtotal DECIMAL(12,2) NOT NULL DEFAULT 0,
  tax_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
  discount_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
  total_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
  version BIGINT NOT NULL DEFAULT 0,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  paid_at DATETIME(6),
  CONSTRAINT uq_combined_invoice UNIQUE (combined_invoice_number),
  CONSTRAINT fk_cb_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants(id),
  CONSTRAINT fk_cb_table FOREIGN KEY (table_id) REFERENCES restaurant_tables(id),
  CONSTRAINT fk_cb_session FOREIGN KEY (requested_by_session_id) REFERENCES customer_sessions(id)
) ENGINE=InnoDB;
CREATE INDEX idx_cb_restaurant_status ON combined_bills(restaurant_id, status);

CREATE TABLE combined_bill_orders (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  combined_bill_id BIGINT NOT NULL,
  order_id BIGINT NOT NULL,
  original_order_amount DECIMAL(12,2) NOT NULL,
  is_active TINYINT(1) NOT NULL DEFAULT 1,
  -- DB-level guarantee: an order can belong to at most one ACTIVE combined bill.
  active_order_key BIGINT GENERATED ALWAYS AS (IF(is_active = 1, order_id, NULL)) STORED,
  CONSTRAINT uq_cbo_active_order UNIQUE (active_order_key),
  CONSTRAINT uq_cbo_pair UNIQUE (combined_bill_id, order_id),
  CONSTRAINT fk_cbo_bill FOREIGN KEY (combined_bill_id) REFERENCES combined_bills(id),
  CONSTRAINT fk_cbo_order FOREIGN KEY (order_id) REFERENCES orders(id)
) ENGINE=InnoDB;

CREATE TABLE combined_bill_payments (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  combined_bill_id BIGINT NOT NULL,
  payment_method VARCHAR(20) NOT NULL,
  gateway_order_id VARCHAR(80),
  transaction_id VARCHAR(80),
  idempotency_key VARCHAR(80),
  amount DECIMAL(12,2) NOT NULL,
  payment_status VARCHAR(20) NOT NULL,
  failure_reason VARCHAR(300),
  paid_at DATETIME(6),
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  CONSTRAINT uq_cbp_txn UNIQUE (transaction_id),
  CONSTRAINT uq_cbp_idem UNIQUE (idempotency_key),
  CONSTRAINT fk_cbp_bill FOREIGN KEY (combined_bill_id) REFERENCES combined_bills(id)
) ENGINE=InnoDB;

CREATE TABLE audit_logs (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  restaurant_id BIGINT,
  actor_type VARCHAR(20) NOT NULL,
  actor_id VARCHAR(40),
  action VARCHAR(60) NOT NULL,
  entity_type VARCHAR(40) NOT NULL,
  entity_id BIGINT,
  details VARCHAR(1000),
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB;
CREATE INDEX idx_audit_entity ON audit_logs(entity_type, entity_id);
CREATE INDEX idx_audit_restaurant ON audit_logs(restaurant_id, created_at);

CREATE TABLE refresh_tokens (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  owner_id BIGINT NOT NULL,
  token_hash CHAR(64) NOT NULL,
  expires_at DATETIME(6) NOT NULL,
  revoked TINYINT(1) NOT NULL DEFAULT 0,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  CONSTRAINT uq_refresh_hash UNIQUE (token_hash),
  CONSTRAINT fk_refresh_owner FOREIGN KEY (owner_id) REFERENCES owners(id)
) ENGINE=InnoDB;
