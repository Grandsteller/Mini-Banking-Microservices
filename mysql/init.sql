-- MySQL initialisation — runs once on first container start (empty volume).
-- Creates one database and one least-privilege user per service.
-- Root is NOT used by any service at runtime.

CREATE DATABASE IF NOT EXISTS account_db     CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS customer_db    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS transaction_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS statement_db   CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- account-service user: only sees account_db
CREATE USER IF NOT EXISTS 'account_user'@'%'     IDENTIFIED BY 'account_pass';
GRANT ALL PRIVILEGES ON account_db.*     TO 'account_user'@'%';

-- customer-service user: only sees customer_db
CREATE USER IF NOT EXISTS 'customer_user'@'%'    IDENTIFIED BY 'customer_pass';
GRANT ALL PRIVILEGES ON customer_db.*    TO 'customer_user'@'%';

-- transaction-service user: only sees transaction_db
CREATE USER IF NOT EXISTS 'transaction_user'@'%' IDENTIFIED BY 'transaction_pass';
GRANT ALL PRIVILEGES ON transaction_db.* TO 'transaction_user'@'%';

-- statement-service user: only sees statement_db
CREATE USER IF NOT EXISTS 'statement_user'@'%' IDENTIFIED BY 'statement_pass';
GRANT ALL PRIVILEGES ON statement_db.* TO 'statement_user'@'%';

FLUSH PRIVILEGES;
