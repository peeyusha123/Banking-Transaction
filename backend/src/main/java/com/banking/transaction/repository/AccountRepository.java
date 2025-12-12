package com.banking.transaction.repository;

import com.banking.transaction.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    
    Optional<Account> findByAccountNumber(String accountNumber);
    
    List<Account> findByAccountHolderAndIsActiveTrue(String accountHolder);
    
    @Query("SELECT a FROM Account a WHERE a.isActive = true AND a.isFrozen = false")
    List<Account> findAllActiveAccounts();
    
    @Query("SELECT a FROM Account a WHERE a.isFrozen = true")
    List<Account> findFrozenAccounts();
    
    @Query("SELECT a FROM Account a WHERE a.balance < :minimumBalance AND a.isActive = true")
    List<Account> findAccountsWithLowBalance(@Param("minimumBalance") Double minimumBalance);
}
