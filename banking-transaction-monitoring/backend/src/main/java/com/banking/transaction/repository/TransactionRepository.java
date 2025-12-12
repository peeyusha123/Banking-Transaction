package com.banking.transaction.repository;

import com.banking.transaction.model.Transaction;
import com.banking.transaction.model.RiskLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    Optional<Transaction> findByTransactionId(String transactionId);
    
    List<Transaction> findByFromAccount(String fromAccount);
    
    List<Transaction> findByToAccount(String toAccount);
    
    List<Transaction> findByRiskLevel(RiskLevel riskLevel);
    
    @Query("SELECT t FROM Transaction t WHERE t.timestamp BETWEEN :startTime AND :endTime")
    List<Transaction> findTransactionsBetween(@Param("startTime") LocalDateTime startTime, 
                                              @Param("endTime") LocalDateTime endTime);
    
    @Query("SELECT t FROM Transaction t WHERE t.amount > :amount")
    List<Transaction> findLargeTransactions(@Param("amount") BigDecimal amount);
    
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.fromAccount = :account AND t.timestamp >= :startTime")
    long countTransactionsByAccountAfterTime(@Param("account") String account, 
                                             @Param("startTime") LocalDateTime startTime);
    
    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.fromAccount = :account AND t.timestamp >= :startTime")
    BigDecimal sumTransactionsByAccount(@Param("account") String account, 
                                        @Param("startTime") LocalDateTime startTime);
}
