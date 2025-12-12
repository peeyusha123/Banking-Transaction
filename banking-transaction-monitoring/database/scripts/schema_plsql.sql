-- Schema (Oracle PL/SQL) for Banking Transaction Monitoring System
-- Creates users, accounts, transactions, audit_log tables and supporting objects

-- Sequence generators
CREATE SEQUENCE seq_user_id START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE seq_account_id START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE seq_transaction_id START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE seq_audit_id START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;

-- USERS table
CREATE TABLE bt_users (
  id            NUMBER PRIMARY KEY,
  username      VARCHAR2(100) UNIQUE NOT NULL,
  email         VARCHAR2(255) UNIQUE NOT NULL,
  password_hash VARCHAR2(512) NOT NULL,
  role          VARCHAR2(50) NOT NULL,
  created_at    TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
  last_login    TIMESTAMP,
  is_active     NUMBER(1) DEFAULT 1 NOT NULL,
  two_factor_enabled NUMBER(1) DEFAULT 0 NOT NULL
);

-- ACCOUNTS table
CREATE TABLE bt_accounts (
  id            NUMBER PRIMARY KEY,
  account_number VARCHAR2(32) UNIQUE NOT NULL,
  account_holder VARCHAR2(255) NOT NULL,
  balance       NUMBER(20,2) DEFAULT 0 NOT NULL,
  account_type  VARCHAR2(50) DEFAULT 'CHECKING' NOT NULL,
  currency      VARCHAR2(10) DEFAULT 'USD' NOT NULL,
  daily_limit   NUMBER(20,2) DEFAULT 50000 NOT NULL,
  monthly_limit NUMBER(20,2) DEFAULT 1500000 NOT NULL,
  created_at    TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
  is_active     NUMBER(1) DEFAULT 1 NOT NULL,
  is_frozen     NUMBER(1) DEFAULT 0 NOT NULL
);

-- TRANSACTIONS table
CREATE TABLE bt_transactions (
  id              NUMBER PRIMARY KEY,
  transaction_id  VARCHAR2(64) UNIQUE NOT NULL,
  from_account_id NUMBER NOT NULL,
  to_account_id   NUMBER NOT NULL,
  amount          NUMBER(20,2) NOT NULL,
  currency        VARCHAR2(10) NOT NULL,
  status          VARCHAR2(50) DEFAULT 'PENDING' NOT NULL,
  risk_level      VARCHAR2(50) DEFAULT 'LOW' NOT NULL,
  created_at      TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
  processed_at    TIMESTAMP,
  description     VARCHAR2(1000),
  flag_reason     VARCHAR2(1000),
  is_anomalous    NUMBER(1) DEFAULT 0,
  suspicion_score NUMBER(5,2) DEFAULT 0,
  device_fingerprint VARCHAR2(512),
  ip_address      VARCHAR2(100)
);

-- AUDIT log table
CREATE TABLE bt_audit_log (
  id          NUMBER PRIMARY KEY,
  entity_name VARCHAR2(100) NOT NULL,
  entity_id   VARCHAR2(100),
  action      VARCHAR2(50) NOT NULL,
  performed_by VARCHAR2(255),
  performed_at TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
  details     CLOB
);

-- Foreign key constraints
ALTER TABLE bt_transactions
  ADD CONSTRAINT fk_txn_from_acc FOREIGN KEY (from_account_id) REFERENCES bt_accounts(id);

ALTER TABLE bt_transactions
  ADD CONSTRAINT fk_txn_to_acc FOREIGN KEY (to_account_id) REFERENCES bt_accounts(id);

-- Indexes for performance
CREATE INDEX idx_txn_from_acc ON bt_transactions(from_account_id);
CREATE INDEX idx_txn_to_acc ON bt_transactions(to_account_id);
CREATE INDEX idx_txn_status ON bt_transactions(status);
CREATE INDEX idx_txn_risk ON bt_transactions(risk_level);
CREATE INDEX idx_accounts_number ON bt_accounts(account_number);

-- Trigger to populate id and transaction_id
CREATE OR REPLACE TRIGGER trg_before_insert_user
BEFORE INSERT ON bt_users
FOR EACH ROW
BEGIN
  IF :NEW.id IS NULL THEN
    :NEW.id := seq_user_id.NEXTVAL;
  END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_before_insert_account
BEFORE INSERT ON bt_accounts
FOR EACH ROW
BEGIN
  IF :NEW.id IS NULL THEN
    :NEW.id := seq_account_id.NEXTVAL;
  END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_before_insert_transaction
BEFORE INSERT ON bt_transactions
FOR EACH ROW
BEGIN
  IF :NEW.id IS NULL THEN
    :NEW.id := seq_transaction_id.NEXTVAL;
  END IF;
  IF :NEW.transaction_id IS NULL THEN
    :NEW.transaction_id := 'TXN' || TO_CHAR(seq_transaction_id.CURRVAL, 'FM000000000');
  END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_before_insert_audit
BEFORE INSERT ON bt_audit_log
FOR EACH ROW
BEGIN
  IF :NEW.id IS NULL THEN
    :NEW.id := seq_audit_id.NEXTVAL;
  END IF;
END;
/
COMMIT;

-- End of schema_plsql.sql
