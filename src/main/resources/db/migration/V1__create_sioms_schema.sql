-- SIOMS CR-003 | Fresh-schema V1 | MySQL 8.4 / InnoDB
-- Replace earlier V1 ONLY if never applied. No DROP, CREATE DATABASE or seed credentials.
-- This is a design draft, not a tested migration. Read CR-003_Warehouse_SRS_Addendum.md.
-- UTC timestamps and monetary totals supplied by application; all history FKs RESTRICT.
-- Cross-row limits, lifecycle transitions, actors and concurrency are service invariants.

CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT FALSE,
    email VARCHAR(254) NOT NULL,
    phone_number VARCHAR(16) NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT uq_users_username UNIQUE (username),
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT ck_users_role CHECK (role IN ('ADMIN','MANAGER','STAFF','CUSTOMER')),
    CONSTRAINT ck_users_active CHECK (active IN (0,1)),
    CONSTRAINT ck_users_customer_phone CHECK (role <> 'CUSTOMER' OR phone_number IS NOT NULL)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE customers (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    address VARCHAR(500) NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT uq_customers_user UNIQUE (user_id),
    CONSTRAINT fk_customers_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE suppliers (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    business_name VARCHAR(150) NOT NULL,
    contact_person_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(16) NOT NULL,
    email VARCHAR(254) NOT NULL,
    address VARCHAR(500) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT ck_suppliers_active CHECK (active IN (0,1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE categories (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500) NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    created_by BIGINT NOT NULL,
    updated_by BIGINT NOT NULL,
    CONSTRAINT uq_categories_name UNIQUE (name),
    CONSTRAINT ck_categories_active CHECK (active IN (0,1)),
    CONSTRAINT fk_categories_created_by FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_categories_updated_by FOREIGN KEY (updated_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE products (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    sku VARCHAR(50) NOT NULL,
    name VARCHAR(150) NOT NULL,
    description TEXT NULL,
    category_id BIGINT NOT NULL,
    selling_price DECIMAL(12,2) NOT NULL,
    low_stock_threshold INT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    created_by BIGINT NOT NULL,
    updated_by BIGINT NOT NULL,
    CONSTRAINT uq_products_sku UNIQUE (sku),
    CONSTRAINT ck_products_price CHECK (selling_price > 0),
    CONSTRAINT ck_products_threshold CHECK (low_stock_threshold >= 0),
    CONSTRAINT ck_products_active CHECK (active IN (0,1)),
    INDEX idx_products_category_active (category_id, active),
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_products_created_by FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_products_updated_by FOREIGN KEY (updated_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE supplier_products (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    supplier_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    offered_price DECIMAL(12,2) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    created_by BIGINT NOT NULL,
    updated_by BIGINT NOT NULL,
    CONSTRAINT uq_supplier_products_pair UNIQUE (supplier_id, product_id),
    CONSTRAINT ck_supplier_products_price CHECK (offered_price > 0),
    CONSTRAINT ck_supplier_products_active CHECK (active IN (0,1)),
    INDEX idx_supplier_products_compare (product_id, active, offered_price),
    CONSTRAINT fk_supplier_products_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_supplier_products_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_supplier_products_created_by FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_supplier_products_updated_by FOREIGN KEY (updated_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE warehouses (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(30) NOT NULL,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(500) NOT NULL,
    pincode VARCHAR(6) NOT NULL,
    capacity_units BIGINT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    created_by BIGINT NOT NULL,
    updated_by BIGINT NOT NULL,
    CONSTRAINT uq_warehouses_code UNIQUE (code),
    CONSTRAINT ck_warehouses_capacity CHECK (capacity_units > 0),
    CONSTRAINT ck_warehouses_active CHECK (active IN (0,1)),
    INDEX idx_warehouses_active_pin (active, pincode),
    CONSTRAINT fk_warehouses_created_by FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_warehouses_updated_by FOREIGN KEY (updated_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE inventory (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    warehouse_id BIGINT NOT NULL,
    available_quantity INT NOT NULL DEFAULT 0,
    damaged_quantity INT NOT NULL DEFAULT 0,
    awaiting_dispatch_quantity INT NOT NULL DEFAULT 0,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT uq_inventory_warehouse_product UNIQUE (warehouse_id, product_id),
    CONSTRAINT ck_inventory_available CHECK (available_quantity >= 0),
    CONSTRAINT ck_inventory_damaged CHECK (damaged_quantity >= 0),
    CONSTRAINT ck_inventory_dispatch CHECK (awaiting_dispatch_quantity >= 0),
    INDEX idx_inventory_product (product_id),
    CONSTRAINT fk_inventory_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_inventory_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE purchase_orders (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(50) NOT NULL,
    supplier_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    total_amount DECIMAL(19,2) NOT NULL,
    expected_delivery_date DATE NULL,
    approved_at DATETIME(6) NULL,
    approved_by BIGINT NULL,
    received_at DATETIME(6) NULL,
    received_by BIGINT NULL,
    cancelled_at DATETIME(6) NULL,
    cancelled_by BIGINT NULL,
    cancellation_reason VARCHAR(500) NULL,
    closed_at DATETIME(6) NULL,
    closed_by BIGINT NULL,
    closure_reason VARCHAR(500) NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    created_by BIGINT NOT NULL,
    updated_by BIGINT NOT NULL,
    CONSTRAINT uq_purchase_orders_number UNIQUE (order_number),
    CONSTRAINT ck_purchase_orders_status CHECK (status IN ('DRAFT','APPROVED','PARTIALLY_RECEIVED','RECEIVED','CLOSED_PARTIAL','CANCELLED')),
    CONSTRAINT ck_purchase_orders_total CHECK (total_amount > 0),
    CONSTRAINT ck_purchase_orders_approved_at CHECK (status NOT IN ('APPROVED','PARTIALLY_RECEIVED','RECEIVED','CLOSED_PARTIAL') OR approved_at IS NOT NULL),
    CONSTRAINT ck_purchase_orders_received_at CHECK ((status = 'RECEIVED') = (received_at IS NOT NULL)),
    CONSTRAINT ck_purchase_orders_cancelled CHECK ((status = 'CANCELLED') = (cancelled_at IS NOT NULL) AND (status <> 'CANCELLED' OR (cancellation_reason IS NOT NULL AND CHAR_LENGTH(TRIM(cancellation_reason)) > 0))),
    INDEX idx_purchase_orders_supplier_date (supplier_id, created_at),
    CONSTRAINT ck_purchase_orders_closed CHECK ((status = 'CLOSED_PARTIAL') = (closed_at IS NOT NULL) AND (status <> 'CLOSED_PARTIAL' OR (closure_reason IS NOT NULL AND CHAR_LENGTH(TRIM(closure_reason)) > 0))),
    INDEX idx_purchase_orders_status_date (status, created_at),
    CONSTRAINT fk_purchase_orders_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_purchase_orders_created_by FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_purchase_orders_updated_by FOREIGN KEY (updated_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_purchase_orders_approved_by FOREIGN KEY (approved_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_purchase_orders_received_by FOREIGN KEY (received_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_purchase_orders_closed_by FOREIGN KEY (closed_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_purchase_orders_cancelled_by FOREIGN KEY (cancelled_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE purchase_order_items (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    purchase_order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(12,2) NOT NULL,
    total_amount DECIMAL(19,2) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT uq_purchase_order_items_pair UNIQUE (purchase_order_id, product_id),
    CONSTRAINT ck_purchase_order_items_quantity CHECK (quantity > 0),
    CONSTRAINT ck_purchase_order_items_price CHECK (unit_price > 0),
    CONSTRAINT ck_purchase_order_items_total CHECK (total_amount > 0 AND total_amount = quantity * unit_price),
    CONSTRAINT fk_purchase_order_items_order FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_purchase_order_items_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE purchase_allocations (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    purchase_order_id BIGINT NOT NULL,
    warehouse_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'RESERVED',
    expected_delivery_date DATE NULL,
    received_at DATETIME(6) NULL,
    received_by BIGINT NULL,
    cancelled_at DATETIME(6) NULL,
    cancelled_by BIGINT NULL,
    cancellation_reason VARCHAR(500) NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    created_by BIGINT NOT NULL,
    updated_by BIGINT NOT NULL,
    CONSTRAINT uq_purchase_allocations_pair UNIQUE (purchase_order_id, warehouse_id),
    CONSTRAINT ck_purchase_allocations_status CHECK (status IN ('RESERVED','RECEIVED','CANCELLED')),
    CONSTRAINT ck_purchase_allocations_received CHECK ((status = 'RECEIVED') = (received_at IS NOT NULL)),
    CONSTRAINT ck_purchase_allocations_cancelled CHECK ((status = 'CANCELLED') = (cancelled_at IS NOT NULL) AND (status <> 'CANCELLED' OR (cancellation_reason IS NOT NULL AND CHAR_LENGTH(TRIM(cancellation_reason)) > 0))),
    INDEX idx_purchase_allocations_warehouse_status (warehouse_id, status),
    CONSTRAINT fk_purchase_allocations_order FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_purchase_allocations_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_purchase_allocations_received_by FOREIGN KEY (received_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_purchase_allocations_cancelled_by FOREIGN KEY (cancelled_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_purchase_allocations_created_by FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_purchase_allocations_updated_by FOREIGN KEY (updated_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE purchase_allocation_items (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    purchase_allocation_id BIGINT NOT NULL,
    purchase_order_item_id BIGINT NOT NULL,
    allocated_quantity INT NOT NULL,
    received_quantity INT NOT NULL DEFAULT 0,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT uq_purchase_allocation_items_pair UNIQUE (purchase_allocation_id, purchase_order_item_id),
    CONSTRAINT ck_purchase_allocation_items_qty CHECK (allocated_quantity > 0 AND received_quantity IN (0, allocated_quantity)),
    CONSTRAINT fk_purchase_allocation_items_allocation FOREIGN KEY (purchase_allocation_id) REFERENCES purchase_allocations(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_purchase_allocation_items_order_item FOREIGN KEY (purchase_order_item_id) REFERENCES purchase_order_items(id) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE sales_orders (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(50) NOT NULL,
    customer_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    total_amount DECIMAL(19,2) NOT NULL,
    delivery_address VARCHAR(500) NOT NULL,
    delivery_pincode VARCHAR(6) NOT NULL,
    idempotency_key VARCHAR(100) COLLATE utf8mb4_0900_as_cs NOT NULL,
    confirmed_at DATETIME(6) NULL,
    confirmed_by BIGINT NULL,
    completed_at DATETIME(6) NULL,
    completed_by BIGINT NULL,
    cancelled_at DATETIME(6) NULL,
    cancelled_by BIGINT NULL,
    cancellation_reason VARCHAR(500) NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    created_by BIGINT NOT NULL,
    updated_by BIGINT NOT NULL,
    CONSTRAINT uq_sales_orders_number UNIQUE (order_number),
    CONSTRAINT uq_sales_orders_request UNIQUE (customer_id, idempotency_key),
    CONSTRAINT ck_sales_orders_status CHECK (status IN ('PENDING','CONFIRMED','PARTIALLY_DISPATCHED','DISPATCHED','COMPLETED','CANCELLED')),
    CONSTRAINT ck_sales_orders_total CHECK (total_amount > 0),
    CONSTRAINT ck_sales_orders_confirmed_at CHECK (status NOT IN ('CONFIRMED','PARTIALLY_DISPATCHED','DISPATCHED','COMPLETED') OR confirmed_at IS NOT NULL),
    CONSTRAINT ck_sales_orders_completed_at CHECK ((status = 'COMPLETED') = (completed_at IS NOT NULL)),
    CONSTRAINT ck_sales_orders_cancelled CHECK ((status = 'CANCELLED') = (cancelled_at IS NOT NULL) AND (status <> 'CANCELLED' OR (cancellation_reason IS NOT NULL AND CHAR_LENGTH(TRIM(cancellation_reason)) > 0))),
    INDEX idx_sales_orders_customer_date (customer_id, created_at),
    INDEX idx_sales_orders_status_date (status, created_at),
    CONSTRAINT fk_sales_orders_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_sales_orders_created_by FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_sales_orders_updated_by FOREIGN KEY (updated_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_sales_orders_confirmed_by FOREIGN KEY (confirmed_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_sales_orders_completed_by FOREIGN KEY (completed_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_sales_orders_cancelled_by FOREIGN KEY (cancelled_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE sales_order_items (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    sales_order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(12,2) NOT NULL,
    total_amount DECIMAL(19,2) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT uq_sales_order_items_pair UNIQUE (sales_order_id, product_id),
    CONSTRAINT ck_sales_order_items_quantity CHECK (quantity > 0),
    CONSTRAINT ck_sales_order_items_price CHECK (unit_price > 0),
    CONSTRAINT ck_sales_order_items_total CHECK (total_amount > 0 AND total_amount = quantity * unit_price),
    CONSTRAINT fk_sales_order_items_order FOREIGN KEY (sales_order_id) REFERENCES sales_orders(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_sales_order_items_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE order_fulfilments (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    sales_order_id BIGINT NOT NULL,
    warehouse_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ALLOCATED',
    dispatched_at DATETIME(6) NULL,
    dispatched_by BIGINT NULL,
    delivered_at DATETIME(6) NULL,
    delivered_by BIGINT NULL,
    cancelled_at DATETIME(6) NULL,
    cancelled_by BIGINT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    created_by BIGINT NOT NULL,
    updated_by BIGINT NOT NULL,
    CONSTRAINT uq_order_fulfilments_pair UNIQUE (sales_order_id, warehouse_id),
    CONSTRAINT ck_order_fulfilments_status CHECK (status IN ('ALLOCATED','DISPATCHED','DELIVERED','CANCELLED')),
    CONSTRAINT ck_order_fulfilments_dispatch CHECK ((status IN ('DISPATCHED','DELIVERED')) = (dispatched_at IS NOT NULL)),
    CONSTRAINT ck_order_fulfilments_delivery CHECK ((status = 'DELIVERED') = (delivered_at IS NOT NULL)),
    CONSTRAINT ck_order_fulfilments_cancel CHECK ((status = 'CANCELLED') = (cancelled_at IS NOT NULL)),
    INDEX idx_order_fulfilments_warehouse_status (warehouse_id, status),
    CONSTRAINT fk_order_fulfilments_order FOREIGN KEY (sales_order_id) REFERENCES sales_orders(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_order_fulfilments_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_order_fulfilments_dispatched_by FOREIGN KEY (dispatched_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_order_fulfilments_delivered_by FOREIGN KEY (delivered_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_order_fulfilments_cancelled_by FOREIGN KEY (cancelled_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_order_fulfilments_created_by FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_order_fulfilments_updated_by FOREIGN KEY (updated_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE order_fulfilment_items (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    fulfilment_id BIGINT NOT NULL,
    sales_order_item_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT uq_order_fulfilment_items_pair UNIQUE (fulfilment_id, sales_order_item_id),
    CONSTRAINT ck_order_fulfilment_items_qty CHECK (quantity > 0),
    CONSTRAINT fk_order_fulfilment_items_fulfilment FOREIGN KEY (fulfilment_id) REFERENCES order_fulfilments(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_order_fulfilment_items_order_item FOREIGN KEY (sales_order_item_id) REFERENCES sales_order_items(id) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE product_returns (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    return_number VARCHAR(50) NOT NULL,
    order_fulfilment_item_id BIGINT NOT NULL,
    warehouse_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    return_condition VARCHAR(20) NOT NULL,
    reason VARCHAR(500) NOT NULL,
    idempotency_key VARCHAR(100) COLLATE utf8mb4_0900_as_cs NOT NULL,
    created_at DATETIME(6) NOT NULL,
    created_by BIGINT NOT NULL,
    CONSTRAINT uq_product_returns_number UNIQUE (return_number),
    CONSTRAINT uq_product_returns_request UNIQUE (order_fulfilment_item_id, idempotency_key),
    CONSTRAINT ck_product_returns_quantity CHECK (quantity > 0),
    CONSTRAINT ck_product_returns_condition CHECK (return_condition IN ('SELLABLE','DAMAGED')),
    CONSTRAINT fk_product_returns_item FOREIGN KEY (order_fulfilment_item_id) REFERENCES order_fulfilment_items(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_product_returns_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_product_returns_created_by FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE stock_movements (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    inventory_id BIGINT NOT NULL,
    movement_type VARCHAR(30) NOT NULL,
    stock_type VARCHAR(20) NOT NULL,
    quantity_change INT NOT NULL,
    quantity_before INT NOT NULL,
    quantity_after INT NOT NULL,
    purchase_allocation_item_id BIGINT NULL,
    order_fulfilment_item_id BIGINT NULL,
    product_return_id BIGINT NULL,
    reason VARCHAR(500) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    created_by BIGINT NOT NULL,
    CONSTRAINT ck_stock_movements_type CHECK (movement_type IN ('PURCHASE','SALE','DISPATCH','CANCELLATION','RETURN','DAMAGE','ADJUSTMENT','DISPOSAL')),
    CONSTRAINT ck_stock_movements_stock_type CHECK (stock_type IN ('AVAILABLE','DAMAGED','AWAITING_DISPATCH')),
    CONSTRAINT ck_stock_movements_change CHECK (quantity_change <> 0),
    CONSTRAINT ck_stock_movements_before CHECK (quantity_before >= 0),
    CONSTRAINT ck_stock_movements_after CHECK (quantity_after >= 0 AND quantity_after = quantity_before + quantity_change),
    INDEX idx_stock_movements_inventory_date (inventory_id, created_at),
    CONSTRAINT fk_stock_movements_inventory FOREIGN KEY (inventory_id) REFERENCES inventory(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_stock_movements_purchase_item FOREIGN KEY (purchase_allocation_item_id) REFERENCES purchase_allocation_items(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_stock_movements_sales_item FOREIGN KEY (order_fulfilment_item_id) REFERENCES order_fulfilment_items(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_stock_movements_return FOREIGN KEY (product_return_id) REFERENCES product_returns(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_stock_movements_created_by FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Service invariants (see addendum for complete rules):
-- Customer signup creates user/customer atomically; assigns CUSTOMER and active=true.
-- Order totals = sum of item totals; immutable price snapshots and delivery details.
-- Lock parent order/return source first, then warehouse rows by ascending id, then inventory
-- rows by (warehouse_id, product_id). All capacity writers use the same warehouse lock.
-- Use current/locking reads or READ COMMITTED for capacity and stock checks after locks.
-- Allocation item must belong to the same parent order as its allocation/fulfilment.
-- Sum of allocation quantities per order item equals ordered quantity at approval/confirmation.
-- Incoming reserved = sum allocated quantities for RESERVED purchase allocations.
-- Occupied = available + damaged + awaiting dispatch; committed = occupied + incoming reserved.
-- Receive each allocation once and completely; received quantities all equal allocated.
-- Confirm sale atomically: available -> awaiting dispatch across all allocations.
-- Dispatch once: decrement awaiting dispatch; cancel only before any dispatch: reverse allocation.
-- Return only completed orders; total returned per fulfilment item <= its allocated quantity.
-- Return warehouse chosen by configured PIN priority, active and sufficient uncommitted capacity.
-- StockMovement sources must match event type/product/warehouse; paired moves logged atomically.
-- Audit events and returns append-only; identical retries no-op; conflicting replay rejected.
-- Validate all bounds, role permissions, PINs, timestamp/actor pairs, statuses and index plans.
