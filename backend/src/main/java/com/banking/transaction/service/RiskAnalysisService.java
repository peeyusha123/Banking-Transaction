package com.banking.transaction.service;

import com.banking.transaction.model.Account;
import com.banking.transaction.model.RiskLevel;
import com.banking.transaction.model.Transaction;
import com.banking.transaction.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class RiskAnalysisService {
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    // Risk thresholds
    private static final Double HIGH_TRANSACTION_AMOUNT_THRESHOLD = 10000.0;
    private static final Double CRITICAL_TRANSACTION_AMOUNT_THRESHOLD = 50000.0;
    private static final Double HIGH_DAILY_LIMIT_PERCENTAGE = 0.8;
    private static final Double CRITICAL_DAILY_LIMIT_PERCENTAGE = 0.95;
    private static final int ANOMALOUS_TRANSACTION_THRESHOLD = 5; // 5 transactions in 1 hour
    
    /**
     * Analyze overall risk level of a transaction
     */
    public RiskLevel analyzeRisk(Transaction transaction, Account account) {
        Double riskScore = calculateRiskScore(transaction, account);
        
        if (riskScore >= 80) {
            transaction.setIsAnomalous(true);
            return RiskLevel.CRITICAL;
        } else if (riskScore >= 60) {
            transaction.setIsAnomalous(true);
            return RiskLevel.HIGH;
        } else if (riskScore >= 40) {
            return RiskLevel.MEDIUM;
        } else {
            return RiskLevel.LOW;
        }
    }
    
    /**
     * Calculate comprehensive risk score (0-100)
     */
    public Double calculateRiskScore(Transaction transaction, Account account) {
        Double riskScore = 0.0;
        
        // 1. Transaction amount risk (max 30 points)
        riskScore += evaluateAmountRisk(transaction.getAmount(), account.getDailyLimit()) * 30;
        
        // 2. Daily transaction pattern risk (max 25 points)
        riskScore += evaluateDailyPatternRisk(transaction.getFromAccountId()) * 25;
        
        // 3. Unusual location/device risk (max 20 points)
        riskScore += evaluateDeviceLocationRisk(transaction.getIpAddress(), transaction.getDeviceFingerprint()) * 20;
        
        // 4. Account velocity risk (max 15 points)
        riskScore += evaluateVelocityRisk(transaction.getFromAccountId()) * 15;
        
        // 5. Account age and history (max 10 points)
        riskScore += evaluateAccountHistoryRisk(account) * 10;
        
        return Math.min(riskScore, 100.0);
    }
    
    /**
     * Calculate suspicion score based on multiple factors (0-100)
     */
    public Double calculateSuspicionScore(Transaction transaction, Account account) {
        Double score = calculateRiskScore(transaction, account);
        
        // Adjust score based on transaction frequency
        int recentTransactionCount = transactionRepository
            .findRecentTransactionsByAccount(
                transaction.getFromAccountId(), 
                LocalDateTime.now().minusHours(1)
            ).size();
        
        if (recentTransactionCount > ANOMALOUS_TRANSACTION_THRESHOLD) {
            score += 15;
        }
        
        return Math.min(score, 100.0);
    }
    
    /**
     * Evaluate risk based on transaction amount
     * Returns normalized score (0.0 - 1.0)
     */
    private Double evaluateAmountRisk(Double amount, Double dailyLimit) {
        if (amount >= CRITICAL_TRANSACTION_AMOUNT_THRESHOLD) {
            return 1.0;
        } else if (amount >= HIGH_TRANSACTION_AMOUNT_THRESHOLD) {
            return 0.7;
        }
        
        Double percentageOfLimit = amount / dailyLimit;
        if (percentageOfLimit >= CRITICAL_DAILY_LIMIT_PERCENTAGE) {
            return 1.0;
        } else if (percentageOfLimit >= HIGH_DAILY_LIMIT_PERCENTAGE) {
            return 0.7;
        } else if (percentageOfLimit >= 0.5) {
            return 0.4;
        }
        
        return 0.1;
    }
    
    /**
     * Evaluate daily transaction pattern
     */
    private Double evaluateDailyPatternRisk(Long accountId) {
        LocalDateTime oneDayAgo = LocalDateTime.now().minusDays(1);
        List<Transaction> recentTransactions = transactionRepository
            .findRecentTransactionsByAccount(accountId, oneDayAgo);
        
        // Flag if more than 10 transactions in a day
        if (recentTransactions.size() > 10) {
            return 0.8;
        } else if (recentTransactions.size() > 5) {
            return 0.5;
        }
        
        return 0.1;
    }
    
    /**
     * Evaluate device and location-based risk
     */
    private Double evaluateDeviceLocationRisk(String ipAddress, String deviceFingerprint) {
        // Placeholder for ML-based anomaly detection
        // In production, this would connect to geolocation and device tracking services
        
        if (ipAddress == null || deviceFingerprint == null) {
            return 0.3; // Increased risk if data is missing
        }
        
        return 0.1; // Low risk if data is present
    }
    
    /**
     * Evaluate transaction velocity risk
     */
    private Double evaluateVelocityRisk(Long accountId) {
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        List<Transaction> recentTransactions = transactionRepository
            .findRecentTransactionsByAccount(accountId, oneHourAgo);
        
        // Flag if more than 3 transactions in 1 hour
        if (recentTransactions.size() > 5) {
            return 1.0;
        } else if (recentTransactions.size() > 3) {
            return 0.7;
        } else if (recentTransactions.size() > 1) {
            return 0.3;
        }
        
        return 0.0;
    }
    
    /**
     * Evaluate account history and profile risk
     */
    private Double evaluateAccountHistoryRisk(Account account) {
        // New account - higher risk
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        if (account.getCreatedAt().isAfter(thirtyDaysAgo)) {
            return 0.8;
        }
        
        // Account with low balance - lower risk of large fraud
        if (account.getBalance() < 1000) {
            return 0.2;
        }
        
        return 0.3;
    }
    
    /**
     * Flag an account for suspicious activity
     */
    public void flagAccountForReview(Long accountId, String reason) {
        List<Transaction> flaggedTransactions = transactionRepository
            .findTransactionsByAccountId(accountId);
        
        for (Transaction t : flaggedTransactions) {
            if (t.getSuspicionScore() > 70) {
                t.setIsAnomalous(true);
                t.setFlagReason(reason);
                transactionRepository.save(t);
            }
        }
    }
    
    /**
     * Get high-risk transactions for analyst review
     */
    public List<Transaction> getHighRiskTransactions(Double threshold) {
        return transactionRepository.findHighSuspicionTransactions(threshold);
    }
}
