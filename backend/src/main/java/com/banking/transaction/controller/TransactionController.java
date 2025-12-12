package com.banking.transaction.controller;

import com.banking.transaction.model.Transaction;
import com.banking.transaction.model.TransactionStatus;
import com.banking.transaction.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*", maxAge = 3600)
public class TransactionController {
    
    @Autowired
    private TransactionService transactionService;
    
    @Autowired
    private com.banking.transaction.service.TransactionProcedureService transactionProcedureService;
    
    /**
     * Initiate a new transaction
     */
    @PostMapping("/initiate")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> initiateTransaction(@RequestBody TransactionRequest request) {
        try {
            Transaction transaction = transactionService.initiateTransaction(
                request.getFromAccountId(),
                request.getToAccountId(),
                request.getAmount(),
                request.getDescription(),
                request.getDeviceFingerprint(),
                request.getIpAddress()
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Transaction initiated successfully");
            response.put("transaction", transaction);
            response.put("status", transaction.getStatus());
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("error", e.getMessage()));
        }
    }
    
    /**
     * Get all transactions for an account
     */
    @GetMapping("/account/{accountId}")
    @PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<?> getAccountTransactions(@PathVariable Long accountId) {
        try {
            List<Transaction> transactions = transactionService.getAccountTransactions(accountId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", transactions.size());
            response.put("transactions", transactions);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("error", e.getMessage()));
        }
    }
    
    /**
     * Get flagged transactions for review
     */
    @GetMapping("/flagged")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public ResponseEntity<?> getFlaggedTransactions() {
        try {
            List<Transaction> flaggedTransactions = transactionService.getFlaggedTransactions();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", flaggedTransactions.size());
            response.put("transactions", flaggedTransactions);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("error", e.getMessage()));
        }
    }
    
    /**
     * Get anomalous transactions
     */
    @GetMapping("/anomalous")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public ResponseEntity<?> getAnomalousTransactions() {
        try {
            List<Transaction> anomalousTransactions = transactionService.getAnomalousTransactions();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", anomalousTransactions.size());
            response.put("transactions", anomalousTransactions);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("error", e.getMessage()));
        }
    }
    
    /**
     * Approve a flagged transaction
     */
    @PostMapping("/{transactionId}/approve")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public ResponseEntity<?> approveTransaction(@PathVariable Long transactionId) {
        try {
            Transaction approvedTransaction = transactionService.approveTransaction(transactionId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Transaction approved");
            response.put("transaction", approvedTransaction);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("error", e.getMessage()));
        }
    }
    
    /**
     * Reject a flagged transaction
     */
    @PostMapping("/{transactionId}/reject")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public ResponseEntity<?> rejectTransaction(@PathVariable Long transactionId, 
                                               @RequestParam String reason) {
        try {
            Transaction rejectedTransaction = transactionService.rejectTransaction(transactionId, reason);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Transaction rejected");
            response.put("transaction", rejectedTransaction);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("error", e.getMessage()));
        }
    }
    
    /**
     * Get transactions by status
     */
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public ResponseEntity<?> getTransactionsByStatus(@PathVariable String status) {
        try {
            TransactionStatus transactionStatus = TransactionStatus.valueOf(status.toUpperCase());
            List<Transaction> transactions = transactionService.getTransactionsByStatus(transactionStatus);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("status", status);
            response.put("count", transactions.size());
            response.put("transactions", transactions);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("error", e.getMessage()));
        }
    }
    
    /**
     * Get daily transaction sum for an account
     */
    @GetMapping("/account/{accountId}/daily-sum")
    @PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<?> getDailyTransactionSum(@PathVariable Long accountId, 
                                                    @RequestParam(defaultValue = "1") int daysBack) {
        try {
            Double dailySum = transactionService.getDailyTransactionSum(accountId, daysBack);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("accountId", accountId);
            response.put("daysBack", daysBack);
            response.put("dailySum", dailySum);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("error", e.getMessage()));
        }
    }
    
    /**
     * Initiate a transaction using the DB stored procedure (atomic processing inside DB)
     */
    @PostMapping("/initiate-db")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> initiateTransactionDb(@RequestBody TransactionRequest request) {
        try {
            Map<String, Object> out = transactionProcedureService.createTransaction(
                request.getFromAccountId(), request.getToAccountId(), request.getAmount(),
                request.getIpAddress() == null ? "USD" : request.getIpAddress(),
                request.getDescription(), request.getDeviceFingerprint(), request.getIpAddress()
            );

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("transactionId", out.get("transactionId"));
            response.put("status", out.get("status"));

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("error", e.getMessage()));
        }
    }
    
    // Inner classes for request/response
    public static class TransactionRequest {
        private Long fromAccountId;
        private Long toAccountId;
        private Double amount;
        private String description;
        private String deviceFingerprint;
        private String ipAddress;
        
        // Getters and Setters
        public Long getFromAccountId() { return fromAccountId; }
        public void setFromAccountId(Long fromAccountId) { this.fromAccountId = fromAccountId; }
        
        public Long getToAccountId() { return toAccountId; }
        public void setToAccountId(Long toAccountId) { this.toAccountId = toAccountId; }
        
        public Double getAmount() { return amount; }
        public void setAmount(Double amount) { this.amount = amount; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        
        public String getDeviceFingerprint() { return deviceFingerprint; }
        public void setDeviceFingerprint(String deviceFingerprint) { this.deviceFingerprint = deviceFingerprint; }
        
        public String getIpAddress() { return ipAddress; }
        public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    }
}
