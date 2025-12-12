package com.banking.transaction.service;

import com.banking.transaction.model.Transaction;
import com.banking.transaction.model.TransactionStatus;
import com.banking.transaction.model.RiskLevel;
import com.banking.transaction.repository.TransactionRepository;
import com.banking.transaction.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class TransactionService {
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private AccountRepository accountRepository;
    
    @Autowired
    private RiskAnalysisService riskAnalysisService;
    
    public Transaction createTransaction(String fromAccount, String toAccount, 
                                        BigDecimal amount, String currency, String description) {
        
        // Validate accounts exist
        if (!accountRepository.existsByAccountNumber(fromAccount)) {
            throw new IllegalArgumentException("From account does not exist");
        }
        if (!accountRepository.existsByAccountNumber(toAccount)) {
            throw new IllegalArgumentException("To account does not exist");
        }
        
        // Create transaction
        String transactionId = "TXN-" + UUID.randomUUID();
        Transaction transaction = new Transaction(transactionId, fromAccount, toAccount, amount, currency, TransactionStatus.PENDING);
        transaction.setDescription(description);
        
        // Analyze risk
        RiskLevel riskLevel = riskAnalysisService.analyzeRisk(fromAccount, toAccount, amount);
        transaction.setRiskLevel(riskLevel);
        
        // Set status based on risk
        if (riskLevel == RiskLevel.CRITICAL) {
            transaction.setStatus(TransactionStatus.SUSPICIOUS);
        }
        
        return transactionRepository.save(transaction);
    }
    
    public Transaction approveTransaction(Long transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
        
        transaction.setStatus(TransactionStatus.APPROVED);
        transaction.setUpdatedAt(LocalDateTime.now());
        
        return transactionRepository.save(transaction);
    }
    
    public Transaction rejectTransaction(Long transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
        
        transaction.setStatus(TransactionStatus.REJECTED);
        transaction.setUpdatedAt(LocalDateTime.now());
        
        return transactionRepository.save(transaction);
    }
    
    public List<Transaction> getTransactionsByAccount(String accountNumber) {
        return transactionRepository.findByFromAccount(accountNumber);
    }
    
    public List<Transaction> getSuspiciousTransactions() {
        return transactionRepository.findByStatus(TransactionStatus.SUSPICIOUS);
    }
    
    public List<Transaction> getHighRiskTransactions() {
        return transactionRepository.findByRiskLevel(RiskLevel.HIGH);
    }
    
    public List<Transaction> getCriticalRiskTransactions() {
        return transactionRepository.findByRiskLevel(RiskLevel.CRITICAL);
    }
    
    public Optional<Transaction> getTransactionById(Long id) {
        return transactionRepository.findById(id);
    }
    
    public Optional<Transaction> getTransactionByTransactionId(String transactionId) {
        return transactionRepository.findByTransactionId(transactionId);
    }
    
    public List<Transaction> getTransactionsBetween(LocalDateTime startTime, LocalDateTime endTime) {
        return transactionRepository.findTransactionsBetween(startTime, endTime);
    }
}
