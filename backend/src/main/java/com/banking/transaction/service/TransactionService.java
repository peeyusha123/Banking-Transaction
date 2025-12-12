package com.banking.transaction.service;

import com.banking.transaction.model.*;
import com.banking.transaction.repository.AccountRepository;
import com.banking.transaction.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.List;

@Service
@Transactional
public class TransactionService {
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private AccountRepository accountRepository;
    
    @Autowired
    private RiskAnalysisService riskAnalysisService;
    
    /**
     * Process a new transaction with risk analysis
     */
    public Transaction initiateTransaction(Long fromAccountId, Long toAccountId, 
                                          Double amount, String description, 
                                          String deviceFingerprint, String ipAddress) {
        
        // Validate accounts exist and are active
        Optional<Account> fromAccount = accountRepository.findById(fromAccountId);
        Optional<Account> toAccount = accountRepository.findById(toAccountId);
        
        if (!fromAccount.isPresent() || !toAccount.isPresent()) {
            throw new IllegalArgumentException("Invalid account ID");
        }
        
        if (fromAccount.get().getIsFrozen() || toAccount.get().getIsFrozen()) {
            throw new IllegalArgumentException("One or both accounts are frozen");
        }
        
        if (fromAccount.get().getBalance() < amount) {
            throw new IllegalArgumentException("Insufficient balance");
        }
        
        // Create transaction
        Transaction transaction = new Transaction(fromAccountId, toAccountId, amount, 
                                                  fromAccount.get().getCurrency(), description);
        transaction.setTransactionId(UUID.randomUUID().toString());
        transaction.setDeviceFingerprint(deviceFingerprint);
        transaction.setIpAddress(ipAddress);
        
        // Analyze risk
        RiskLevel riskLevel = riskAnalysisService.analyzeRisk(transaction, fromAccount.get());
        transaction.setRiskLevel(riskLevel);
        
        Double suspicionScore = riskAnalysisService.calculateSuspicionScore(transaction, fromAccount.get());
        transaction.setSuspicionScore(suspicionScore);
        
        // Determine transaction status based on risk
        if (riskLevel == RiskLevel.CRITICAL) {
            transaction.setStatus(TransactionStatus.FLAGGED_FOR_REVIEW);
            transaction.setFlagReason("Critical risk level detected");
        } else if (riskLevel == RiskLevel.HIGH) {
            transaction.setStatus(TransactionStatus.FLAGGED_FOR_REVIEW);
            transaction.setFlagReason("High risk level detected");
        } else {
            transaction.setStatus(TransactionStatus.APPROVED);
        }
        
        Transaction saved = transactionRepository.save(transaction);
        
        // If approved, process immediately
        if (transaction.getStatus() == TransactionStatus.APPROVED) {
            processApprovedTransaction(saved);
        }
        
        return saved;
    }
    
    /**
     * Process approved transaction and update account balances
     */
    @Transactional
    public void processApprovedTransaction(Transaction transaction) {
        Optional<Account> fromAccount = accountRepository.findById(transaction.getFromAccountId());
        Optional<Account> toAccount = accountRepository.findById(transaction.getToAccountId());
        
        if (fromAccount.isPresent() && toAccount.isPresent()) {
            try {
                Account from = fromAccount.get();
                Account to = toAccount.get();
                
                // Update balances
                from.setBalance(from.getBalance() - transaction.getAmount());
                to.setBalance(to.getBalance() + transaction.getAmount());
                
                accountRepository.save(from);
                accountRepository.save(to);
                
                // Update transaction status
                transaction.setStatus(TransactionStatus.COMPLETED);
                transaction.setProcessedAt(LocalDateTime.now());
                transactionRepository.save(transaction);
                
            } catch (Exception e) {
                transaction.setStatus(TransactionStatus.FAILED);
                transaction.setFlagReason("Error processing transaction: " + e.getMessage());
                transactionRepository.save(transaction);
                throw new RuntimeException("Failed to process transaction", e);
            }
        }
    }
    
    /**
     * Get all transactions for an account
     */
    public List<Transaction> getAccountTransactions(Long accountId) {
        return transactionRepository.findTransactionsByAccountId(accountId);
    }
    
    /**
     * Get transactions with specific status
     */
    public List<Transaction> getTransactionsByStatus(TransactionStatus status) {
        return transactionRepository.findTransactionsByStatus(status);
    }
    
    /**
     * Get transactions flagged for review
     */
    public List<Transaction> getFlaggedTransactions() {
        return transactionRepository.findTransactionsByStatus(TransactionStatus.FLAGGED_FOR_REVIEW);
    }
    
    /**
     * Get anomalous transactions
     */
    public List<Transaction> getAnomalousTransactions() {
        return transactionRepository.findAnomalousTransactions();
    }
    
    /**
     * Approve a flagged transaction manually
     */
    @Transactional
    public Transaction approveTransaction(Long transactionId) {
        Optional<Transaction> transaction = transactionRepository.findById(transactionId);
        
        if (transaction.isPresent() && transaction.get().getStatus() == TransactionStatus.FLAGGED_FOR_REVIEW) {
            Transaction t = transaction.get();
            t.setStatus(TransactionStatus.APPROVED);
            processApprovedTransaction(t);
            return transactionRepository.save(t);
        }
        
        throw new IllegalArgumentException("Transaction not found or not in FLAGGED_FOR_REVIEW status");
    }
    
    /**
     * Reject a flagged transaction
     */
    @Transactional
    public Transaction rejectTransaction(Long transactionId, String reason) {
        Optional<Transaction> transaction = transactionRepository.findById(transactionId);
        
        if (transaction.isPresent()) {
            Transaction t = transaction.get();
            t.setStatus(TransactionStatus.REJECTED);
            t.setFlagReason(reason);
            return transactionRepository.save(t);
        }
        
        throw new IllegalArgumentException("Transaction not found");
    }
    
    /**
     * Get daily transaction summary for an account
     */
    public Double getDailyTransactionSum(Long accountId, int daysBack) {
        LocalDateTime date = LocalDateTime.now().minusDays(daysBack);
        Double sum = transactionRepository.calculateDailyTransactionSum(
            accountId, date, TransactionStatus.COMPLETED
        );
        return sum != null ? sum : 0.0;
    }
}
