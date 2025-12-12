package com.banking.transaction.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.sql.Types;
import java.util.HashMap;
import java.util.Map;

@Service
public class TransactionProcedureService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private SimpleJdbcCall createTxnCall;

    @PostConstruct
    public void init() {
        this.createTxnCall = new SimpleJdbcCall(jdbcTemplate)
            .withProcedureName("sp_create_transaction")
            .declareParameters(
                new SqlParameter("p_from_account_id", Types.NUMERIC),
                new SqlParameter("p_to_account_id", Types.NUMERIC),
                new SqlParameter("p_amount", Types.NUMERIC),
                new SqlParameter("p_currency", Types.VARCHAR),
                new SqlParameter("p_description", Types.VARCHAR),
                new SqlParameter("p_device_fp", Types.VARCHAR),
                new SqlParameter("p_ip_address", Types.VARCHAR),
                new SqlOutParameter("p_created_txn_id", Types.VARCHAR),
                new SqlOutParameter("p_status_msg", Types.VARCHAR)
            );
    }

    public Map<String, Object> createTransaction(Long fromAccountId, Long toAccountId, Double amount,
                                                  String currency, String description,
                                                  String deviceFingerprint, String ipAddress) {
        Map<String, Object> in = new HashMap<>();
        in.put("p_from_account_id", fromAccountId);
        in.put("p_to_account_id", toAccountId);
        in.put("p_amount", amount);
        in.put("p_currency", currency);
        in.put("p_description", description);
        in.put("p_device_fp", deviceFingerprint);
        in.put("p_ip_address", ipAddress);

        Map<String, Object> out = createTxnCall.execute(in);
        Map<String, Object> result = new HashMap<>();
        result.put("transactionId", out.get("p_created_txn_id"));
        result.put("status", out.get("p_status_msg"));
        return result;
    }
}
