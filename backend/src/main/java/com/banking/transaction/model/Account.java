package com.banking.transaction.model;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "accounts")
public class Account {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String accountNumber;
    
    @Column(nullable = false)
    private String accountHolder;
    
    @Column(nullable = false)
    private Double balance;
    
    @Column(nullable = false)
    private String accountType; // SAVINGS, CHECKING, BUSINESS
    
    @Column(nullable = false)
    private String currency;
    
    @Column(nullable = false)
    private Double dailyLimit;
    
    @Column(nullable = false)
    private Double monthlyLimit;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    @Column(nullable = false)
    private Boolean isActive = true;
    
    @Column(nullable = false)
    private Boolean isFrozen = false;
    
    // Constructors
    public Account() {}
    
    public Account(String accountNumber, String accountHolder, Double balance, 
                   String accountType, String currency, Double dailyLimit) {
        this.accountNumber = accountNumber;
        this.accountHolder = accountHolder;
        this.balance = balance;
        this.accountType = accountType;
        this.currency = currency;
        this.dailyLimit = dailyLimit;
        this.monthlyLimit = dailyLimit * 30;
        this.createdAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getAccountNumber() {
        return accountNumber;
    }
    
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }
    
    public String getAccountHolder() {
        return accountHolder;
    }
    
    public void setAccountHolder(String accountHolder) {
        this.accountHolder = accountHolder;
    }
    
    public Double getBalance() {
        return balance;
    }
    
    public void setBalance(Double balance) {
        this.balance = balance;
    }
    
    public String getAccountType() {
        return accountType;
    }
    
    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }
    
    public String getCurrency() {
        return currency;
    }
    
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    
    public Double getDailyLimit() {
        return dailyLimit;
    }
    
    public void setDailyLimit(Double dailyLimit) {
        this.dailyLimit = dailyLimit;
    }
    
    public Double getMonthlyLimit() {
        return monthlyLimit;
    }
    
    public void setMonthlyLimit(Double monthlyLimit) {
        this.monthlyLimit = monthlyLimit;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public Boolean getIsFrozen() {
        return isFrozen;
    }
    
    public void setIsFrozen(Boolean isFrozen) {
        this.isFrozen = isFrozen;
    }
}
