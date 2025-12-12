-- Stored procedures and helper functions (Oracle PL/SQL)
-- Provides transaction creation, approval, rejection, basic risk calculation and audit

SET SERVEROUTPUT ON;

-- Helper function: simple risk calculator (returns suspicion score 0-100)
CREATE OR REPLACE FUNCTION fn_calculate_suspicion_score(
  p_amount IN NUMBER,
  p_daily_limit IN NUMBER,
  p_recent_count IN NUMBER,
  p_is_new_account IN NUMBER
) RETURN NUMBER IS
  v_score NUMBER := 0;
BEGIN
  -- Amount contribution
  IF p_amount >= 50000 THEN
    v_score := v_score + 40;
  ELSIF p_amount >= 10000 THEN
    v_score := v_score + 25;
  ELSIF p_amount >= 5000 THEN
    v_score := v_score + 10;
  ELSE
    v_score := v_score + 2;
  END IF;

  -- Daily limit usage
  IF p_daily_limit IS NOT NULL AND p_daily_limit > 0 THEN
    IF p_amount / p_daily_limit >= 0.95 THEN
      v_score := v_score + 25;
    ELSIF p_amount / p_daily_limit >= 0.8 THEN
      v_score := v_score + 15;
    ELSIF p_amount / p_daily_limit >= 0.5 THEN
      v_score := v_score + 6;
    END IF;
  END IF;

  -- Velocity / recent transactions
  IF p_recent_count >= 10 THEN
    v_score := v_score + 15;
  ELSIF p_recent_count >= 5 THEN
    v_score := v_score + 8;
  END IF;

  -- New account penalty
  IF p_is_new_account = 1 THEN
    v_score := v_score + 10;
  END IF;

  IF v_score > 100 THEN
    RETURN 100;
  ELSE
    RETURN v_score;
  END IF;
END fn_calculate_suspicion_score;
/

-- Procedure to create a transaction atomically with risk evaluation
CREATE OR REPLACE PROCEDURE sp_create_transaction(
  p_from_account_id IN NUMBER,
  p_to_account_id   IN NUMBER,
  p_amount          IN NUMBER,
  p_currency        IN VARCHAR2,
  p_description     IN VARCHAR2,
  p_device_fp       IN VARCHAR2,
  p_ip_address      IN VARCHAR2,
  p_created_txn_id  OUT VARCHAR2,
  p_status_msg      OUT VARCHAR2
) IS
  v_from_balance NUMBER;
  v_daily_limit  NUMBER;
  v_recent_count NUMBER;
  v_is_new NUMBER := 0;
  v_score NUMBER;
  v_risk_level VARCHAR2(20) := 'LOW';
  v_txn_id VARCHAR2(64);
BEGIN
  -- Validate accounts
  SELECT balance, daily_limit, created_at INTO v_from_balance, v_daily_limit, v_from_balance
    FROM bt_accounts WHERE id = p_from_account_id FOR UPDATE;

  -- recent transactions count (last 1 hour)
  SELECT COUNT(*) INTO v_recent_count FROM bt_transactions
    WHERE from_account_id = p_from_account_id AND created_at >= SYSTIMESTAMP - INTERVAL '1' HOUR;

  -- new account heuristic (created within 30 days)
  DECLARE
    v_created_at TIMESTAMP;
  BEGIN
    SELECT created_at INTO v_created_at FROM bt_accounts WHERE id = p_from_account_id;
    IF v_created_at >= SYSTIMESTAMP - INTERVAL '30' DAY THEN
      v_is_new := 1;
    END IF;
  EXCEPTION WHEN NO_DATA_FOUND THEN
    v_is_new := 1;
  END;

  -- calculate suspicion score
  v_score := fn_calculate_suspicion_score(p_amount, v_daily_limit, v_recent_count, v_is_new);

  -- determine risk level
  IF v_score >= 80 THEN
    v_risk_level := 'CRITICAL';
  ELSIF v_score >= 60 THEN
    v_risk_level := 'HIGH';
  ELSIF v_score >= 40 THEN
    v_risk_level := 'MEDIUM';
  ELSE
    v_risk_level := 'LOW';
  END IF;

  -- insert transaction (status depends on risk)
  INSERT INTO bt_transactions(
    id, transaction_id, from_account_id, to_account_id, amount, currency, status,
    risk_level, created_at, description, flag_reason, is_anomalous, suspicion_score,
    device_fingerprint, ip_address
  ) VALUES (
    seq_transaction_id.NEXTVAL,
    NULL, -- trigger will set transaction_id
    p_from_account_id, p_to_account_id, p_amount, p_currency,
    CASE WHEN v_risk_level IN ('CRITICAL','HIGH') THEN 'FLAGGED_FOR_REVIEW' ELSE 'PENDING' END,
    v_risk_level, SYSTIMESTAMP, p_description,
    CASE WHEN v_risk_level IN ('CRITICAL','HIGH') THEN 'Auto-flagged based on risk score' ELSE NULL END,
    CASE WHEN v_risk_level IN ('CRITICAL','HIGH') THEN 1 ELSE 0 END,
    v_score, p_device_fp, p_ip_address
  );

  -- get generated transaction_id
  SELECT transaction_id INTO v_txn_id FROM bt_transactions WHERE id = seq_transaction_id.CURRVAL;

  p_created_txn_id := v_txn_id;

  -- If low or medium risk, process immediately (debit/credit)
  IF v_risk_level IN ('LOW','MEDIUM') THEN
    -- check sufficient funds
    SELECT balance INTO v_from_balance FROM bt_accounts WHERE id = p_from_account_id FOR UPDATE;
    IF v_from_balance < p_amount THEN
      p_status_msg := 'INSUFFICIENT_FUNDS';
      -- set transaction status to FAILED
      UPDATE bt_transactions SET status = 'FAILED', flag_reason = 'Insufficient funds'
       WHERE transaction_id = v_txn_id;
    ELSE
      -- debit and credit
      UPDATE bt_accounts SET balance = balance - p_amount WHERE id = p_from_account_id;
      UPDATE bt_accounts SET balance = balance + p_amount WHERE id = p_to_account_id;
      UPDATE bt_transactions SET status = 'COMPLETED', processed_at = SYSTIMESTAMP
        WHERE transaction_id = v_txn_id;
      p_status_msg := 'COMPLETED';
    END IF;
  ELSE
    p_status_msg := 'FLAGGED_FOR_REVIEW';
  END IF;

  -- audit
  INSERT INTO bt_audit_log(id, entity_name, entity_id, action, performed_by, details)
    VALUES (seq_audit_id.NEXTVAL, 'TRANSACTION', v_txn_id, 'CREATE', USER, 'suspicion_score='||v_score||',risk='||v_risk_level);

  COMMIT;
EXCEPTION
  WHEN OTHERS THEN
    ROLLBACK;
    p_created_txn_id := NULL;
    p_status_msg := 'ERROR: ' || SQLERRM;
END sp_create_transaction;
/

-- Procedure to approve a flagged transaction and process balances
CREATE OR REPLACE PROCEDURE sp_approve_transaction(p_transaction_id IN VARCHAR2, p_performed_by IN VARCHAR2, p_msg OUT VARCHAR2) IS
  v_txn_id NUMBER;
  v_amount NUMBER;
  v_from_acc NUMBER;
  v_to_acc NUMBER;
  v_status VARCHAR2(50);
BEGIN
  SELECT id, amount, from_account_id, to_account_id, status INTO v_txn_id, v_amount, v_from_acc, v_to_acc, v_status
    FROM bt_transactions WHERE transaction_id = p_transaction_id FOR UPDATE;

  IF v_status != 'FLAGGED_FOR_REVIEW' THEN
    p_msg := 'NOT_IN_FLAGGED_STATUS';
    RETURN;
  END IF;

  -- check balance
  SELECT balance INTO v_amount FROM bt_accounts WHERE id = v_from_acc FOR UPDATE;
  IF v_amount < (SELECT amount FROM bt_transactions WHERE id = v_txn_id) THEN
    UPDATE bt_transactions SET status = 'FAILED', flag_reason = 'Insufficient funds on approval'
      WHERE id = v_txn_id;
    p_msg := 'FAILED_INSUFFICIENT_FUNDS';
    RETURN;
  END IF;

  -- process
  UPDATE bt_accounts SET balance = balance - (SELECT amount FROM bt_transactions WHERE id = v_txn_id) WHERE id = v_from_acc;
  UPDATE bt_accounts SET balance = balance + (SELECT amount FROM bt_transactions WHERE id = v_txn_id) WHERE id = v_to_acc;

  UPDATE bt_transactions SET status = 'COMPLETED', processed_at = SYSTIMESTAMP WHERE id = v_txn_id;

  INSERT INTO bt_audit_log(id, entity_name, entity_id, action, performed_by, details)
    VALUES (seq_audit_id.NEXTVAL, 'TRANSACTION', p_transaction_id, 'APPROVED', p_performed_by, 'approved by '||p_performed_by);

  p_msg := 'APPROVED_AND_PROCESSED';
  COMMIT;
EXCEPTION
  WHEN NO_DATA_FOUND THEN
    p_msg := 'TRANSACTION_NOT_FOUND';
    ROLLBACK;
  WHEN OTHERS THEN
    p_msg := 'ERROR: ' || SQLERRM;
    ROLLBACK;
END sp_approve_transaction;
/

-- Procedure to reject a flagged transaction
CREATE OR REPLACE PROCEDURE sp_reject_transaction(p_transaction_id IN VARCHAR2, p_performed_by IN VARCHAR2, p_reason IN VARCHAR2, p_msg OUT VARCHAR2) IS
  v_txn_id NUMBER;
BEGIN
  SELECT id INTO v_txn_id FROM bt_transactions WHERE transaction_id = p_transaction_id FOR UPDATE;
  UPDATE bt_transactions SET status = 'REJECTED', flag_reason = p_reason WHERE id = v_txn_id;
  INSERT INTO bt_audit_log(id, entity_name, entity_id, action, performed_by, details)
    VALUES (seq_audit_id.NEXTVAL, 'TRANSACTION', p_transaction_id, 'REJECTED', p_performed_by, p_reason);
  p_msg := 'REJECTED';
  COMMIT;
EXCEPTION
  WHEN NO_DATA_FOUND THEN
    p_msg := 'TRANSACTION_NOT_FOUND';
    ROLLBACK;
  WHEN OTHERS THEN
    p_msg := 'ERROR: ' || SQLERRM;
    ROLLBACK;
END sp_reject_transaction;
/
-- End of procedures_plsql.sql
