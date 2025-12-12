-- Seed data for testing (Oracle PL/SQL)

-- Insert sample users
INSERT INTO bt_users(id, username, email, password_hash, role, created_at, last_login, is_active)
VALUES (seq_user_id.NEXTVAL, 'admin', 'admin@example.com', 'HASHED_PASSWORD_PLACEHOLDER', 'ADMIN', SYSTIMESTAMP, SYSTIMESTAMP, 1);

INSERT INTO bt_users(id, username, email, password_hash, role, created_at, last_login, is_active)
VALUES (seq_user_id.NEXTVAL, 'alice', 'alice@example.com', 'HASHED_PASSWORD_PLACEHOLDER', 'USER', SYSTIMESTAMP - INTERVAL '60' DAY, SYSTIMESTAMP - INTERVAL '1' DAY, 1);

INSERT INTO bt_users(id, username, email, password_hash, role, created_at, last_login, is_active)
VALUES (seq_user_id.NEXTVAL, 'bob', 'bob@example.com', 'HASHED_PASSWORD_PLACEHOLDER', 'USER', SYSTIMESTAMP - INTERVAL '10' DAY, SYSTIMESTAMP - INTERVAL '2' DAY, 1);

-- Insert sample accounts
INSERT INTO bt_accounts(id, account_number, account_holder, balance, account_type, currency, daily_limit, monthly_limit, created_at)
VALUES (seq_account_id.NEXTVAL, 'ACCT000001', 'Alice', 20000, 'CHECKING', 'USD', 50000, 1500000, SYSTIMESTAMP - INTERVAL '400' DAY);

INSERT INTO bt_accounts(id, account_number, account_holder, balance, account_type, currency, daily_limit, monthly_limit, created_at)
VALUES (seq_account_id.NEXTVAL, 'ACCT000002', 'Bob', 1000, 'SAVINGS', 'USD', 10000, 300000, SYSTIMESTAMP - INTERVAL '20' DAY);

-- Insert a low-risk completed transaction
INSERT INTO bt_transactions(id, transaction_id, from_account_id, to_account_id, amount, currency, status, risk_level, created_at, processed_at, description, is_anomalous, suspicion_score)
VALUES (seq_transaction_id.NEXTVAL, 'TXN000000001', 1, 2, 150.00, 'USD', 'COMPLETED', 'LOW', SYSTIMESTAMP - INTERVAL '2' DAY, SYSTIMESTAMP - INTERVAL '2' DAY, 'Payment for services', 0, 5.0);

-- Insert a flagged high-risk transaction sample
INSERT INTO bt_transactions(id, transaction_id, from_account_id, to_account_id, amount, currency, status, risk_level, created_at, description, is_anomalous, suspicion_score, flag_reason)
VALUES (seq_transaction_id.NEXTVAL, 'TXN000000002', 2, 1, 20000.00, 'USD', 'FLAGGED_FOR_REVIEW', 'HIGH', SYSTIMESTAMP - INTERVAL '1' HOUR, 'Large transfer', 1, 75.0, 'Auto-flagged due to high amount');

COMMIT;

-- End of seed_data_plsql.sql
