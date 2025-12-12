package com.banking.transaction.controller;

import com.banking.transaction.model.Account;
import com.banking.transaction.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/accounts")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AccountController {
    
    @Autowired
    private AccountRepository accountRepository;
    
    /**
     * Get account by ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<?> getAccount(@PathVariable Long id) {
        try {
            Optional<Account> account = accountRepository.findById(id);
            
            if (account.isPresent()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("account", account.get());
                return ResponseEntity.ok(response);
            }
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("error", "Account not found"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("error", e.getMessage()));
        }
    }
    
    /**
     * Get account by account number
     */
    @GetMapping("/number/{accountNumber}")
    @PreAuthorize("hasAnyRole('USER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<?> getAccountByNumber(@PathVariable String accountNumber) {
        try {
            Optional<Account> account = accountRepository.findByAccountNumber(accountNumber);
            
            if (account.isPresent()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("account", account.get());
                return ResponseEntity.ok(response);
            }
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("error", "Account not found"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("error", e.getMessage()));
        }
    }
    
    /**
     * Get all active accounts
     */
    @GetMapping("/active")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getActiveAccounts() {
        try {
            List<Account> accounts = accountRepository.findAllActiveAccounts();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", accounts.size());
            response.put("accounts", accounts);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("error", e.getMessage()));
        }
    }
    
    /**
     * Freeze an account
     */
    @PostMapping("/{id}/freeze")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> freezeAccount(@PathVariable Long id) {
        try {
            Optional<Account> account = accountRepository.findById(id);
            
            if (account.isPresent()) {
                Account acc = account.get();
                acc.setIsFrozen(true);
                accountRepository.save(acc);
                
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Account frozen successfully");
                response.put("account", acc);
                
                return ResponseEntity.ok(response);
            }
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("error", "Account not found"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("error", e.getMessage()));
        }
    }
    
    /**
     * Unfreeze an account
     */
    @PostMapping("/{id}/unfreeze")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> unfreezeAccount(@PathVariable Long id) {
        try {
            Optional<Account> account = accountRepository.findById(id);
            
            if (account.isPresent()) {
                Account acc = account.get();
                acc.setIsFrozen(false);
                accountRepository.save(acc);
                
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Account unfrozen successfully");
                response.put("account", acc);
                
                return ResponseEntity.ok(response);
            }
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("error", "Account not found"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("error", e.getMessage()));
        }
    }
    
    /**
     * Create new account
     */
    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createAccount(@RequestBody AccountRequest request) {
        try {
            Account account = new Account(
                request.getAccountNumber(),
                request.getAccountHolder(),
                request.getBalance(),
                request.getAccountType(),
                request.getCurrency(),
                request.getDailyLimit()
            );
            
            Account saved = accountRepository.save(account);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Account created successfully");
            response.put("account", saved);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("error", e.getMessage()));
        }
    }
    
    // Request class
    public static class AccountRequest {
        private String accountNumber;
        private String accountHolder;
        private Double balance;
        private String accountType;
        private String currency;
        private Double dailyLimit;
        
        // Getters and Setters
        public String getAccountNumber() { return accountNumber; }
        public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
        
        public String getAccountHolder() { return accountHolder; }
        public void setAccountHolder(String accountHolder) { this.accountHolder = accountHolder; }
        
        public Double getBalance() { return balance; }
        public void setBalance(Double balance) { this.balance = balance; }
        
        public String getAccountType() { return accountType; }
        public void setAccountType(String accountType) { this.accountType = accountType; }
        
        public String getCurrency() { return currency; }
        public void setCurrency(String currency) { this.currency = currency; }
        
        public Double getDailyLimit() { return dailyLimit; }
        public void setDailyLimit(Double dailyLimit) { this.dailyLimit = dailyLimit; }
    }
}
