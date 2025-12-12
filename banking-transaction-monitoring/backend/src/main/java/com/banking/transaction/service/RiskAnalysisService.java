package com.banking.transaction.service;

import com.banking.transaction.model.Transaction;
import com.banking.transaction.model.RiskLevel;
import com.banking.transaction.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class RiskAnalysisService {
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    private static final BigDecimal HIGH_TRANSACTION_THRESHOLD = new BigDecimal("100000");
    private static final BigDecimal CRITICAL_TRANSACTION_THRESHOLD = new BigDecimal("500000");
    private static final int TRANSACTION_COUNT_THRESHOLD = 10;
    private static final BigDecimal DAILY_LIMIT_THRESHOLD = new BigDecimal("1000000");
    
    public RiskLevel analyzeRisk(String fromAccount, String toAccount, BigDecimal amount) {
        
        // Check transaction amount
        if (amount.compareTo(CRITICAL_TRANSACTION_THRESHOLD) > 0) {
            return RiskLevel.CRITICAL;
        }
        
        if (amount.compareTo(HIGH_TRANSACTION_THRESHOLD) > 0) {
            return RiskLevel.HIGH;
        }
        
        // Check transaction frequency
        LocalDateTime oneDayAgo = LocalDateTime.now().minusDays(1);
        long transactionCount = transactionRepository.countTransactionsByAccountAfterTime(fromAccount, oneDayAgo);
        
        if (transactionCount > TRANSACTION_COUNT_THRESHOLD) {
            return RiskLevel.HIGH;
        }
        
        // Check daily transaction sum
        BigDecimal dailySum = transactionRepository.sumTransactionsByAccount(fromAccount, oneDayAgo);
        if (dailySum != null && dailySum.compareTo(DAILY_LIMIT_THRESHOLD) > 0) {
            return RiskLevel.HIGH;
        }
        
        // Check for suspicious patterns (same recipient multiple times)
        long toAccountCount = transactionRepository.findByFromAccount(fromAccount).stream()
                .filter(t -> t.getToAccount().equals(toAccount) && t.getTimestamp().isAfter(oneDayAgo))
                .count();
        
        if (toAccountCount >= 3) {
            return RiskLevel.MEDIUM;
        }
        
        return RiskLevel.LOW;
    }
    
    public boolean isSuspiciousPattern(String fromAccount, String toAccount) {
        // Additional pattern detection logic
        LocalDateTime oneWeekAgo = LocalDateTime.now().minusWeeks(1);
        long suspiciousCount = transactionRepository.findByFromAccount(fromAccount).stream()
                .filter(t -> t.getToAccount().equals(toAccount) && t.getTimestamp().isAfter(oneWeekAgo))
                .count();
        
        return suspiciousCount > 5;
    }
}
