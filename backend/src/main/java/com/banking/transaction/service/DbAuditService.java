package com.banking.transaction.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class DbAuditService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public void audit(String entityName, String entityId, String action, String performedBy, String details) {
        String sql = "INSERT INTO bt_audit_log(id, entity_name, entity_id, action, performed_by, details) VALUES (seq_audit_id.NEXTVAL, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql, entityName, entityId, action, performedBy, details);
    }
}
