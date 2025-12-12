package com.banking.transaction.repository;

import com.banking.transaction.model.Transaction;
import com.banking.transaction.model.TransactionStatus;
import com.banking.transaction.model.RiskLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    Optional<Transaction> findByTransactionId(String transactionId);
    
    @Query("SELECT t FROM Transaction t WHERE t.fromAccountId = :accountId OR t.toAccountId = :accountId ORDER BY t.createdAt DESC")
    List<Transaction> findTransactionsByAccountId(@Param("accountId") Long accountId);
    
    @Query("SELECT t FROM Transaction t WHERE t.status = :status ORDER BY t.createdAt DESC")
    List<Transaction> findTransactionsByStatus(@Param("status") TransactionStatus status);
    
    @Query("SELECT t FROM Transaction t WHERE t.riskLevel = :riskLevel ORDER BY t.suspicionScore DESC")
    List<Transaction> findTransactionsByRiskLevel(@Param("riskLevel") RiskLevel riskLevel);
    
    @Query("SELECT t FROM Transaction t WHERE t.isAnomalous = true ORDER BY t.createdAt DESC")
    List<Transaction> findAnomalousTransactions();
    
    @Query("SELECT t FROM Transaction t WHERE t.createdAt BETWEEN :startDate AND :endDate AND t.status = :status")
    List<Transaction> findTransactionsByDateRangeAndStatus(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        @Param("status") TransactionStatus status
    );
    
    @Query("SELECT t FROM Transaction t WHERE t.fromAccountId = :accountId AND t.createdAt >= :date")
    List<Transaction> findRecentTransactionsByAccount(@Param("accountId") Long accountId, @Param("date") LocalDateTime date);
    
    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.fromAccountId = :accountId AND t.createdAt >= :date AND t.status = :status")
    Double calculateDailyTransactionSum(
        @Param("accountId") Long accountId,
        @Param("date") LocalDateTime date,
        @Param("status") TransactionStatus status
    );
    
    @Query("SELECT t FROM Transaction t WHERE t.suspicionScore > :threshold ORDER BY t.suspicionScore DESC")
    List<Transaction> findHighSuspicionTransactions(@Param("threshold") Double threshold);
}
