package com.example.bank.service;

import java.util.List;

/**
 * @author Rishika
 **/
import com.example.bank.entity.Account;
import com.example.bank.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    public void createAccount(Long userId, String email) {
        Account account = new Account();
        account.setUserId(userId);
        account.setBalance(0.0);
        accountRepository.save(account);
        // Send account creation notification via Kafka, including email
        kafkaTemplate.send("account-created-email-topic", email);
    }

    public Account getAccount(Long accountNumber) {
        return accountRepository.findById(accountNumber).orElseThrow(() -> new RuntimeException("Account not found"));
    }

    public List<Account> getUserAccounts(Long userId) {
        return accountRepository.findByUserId(userId);
    }

    public Double getBalance(Long accountNumber) {
        Account account = getAccount(accountNumber);
        return account.getBalance();
    }


    public void deposit(Long accountNumber, Double amount, String email, String userDetails) {
        Account account = getAccount(accountNumber);
        if (amount <= 0) throw new IllegalArgumentException("Deposit amount must be positive");
        account.setBalance(account.getBalance() + amount);
        accountRepository.save(account);
        String transactionDetails = "Deposit of " + amount + " to account " + accountNumber;
        if (userDetails != null && !userDetails.isEmpty()) {
            transactionDetails += " (Details: " + userDetails + ")";
        }
        kafkaTemplate.send("transaction-email-topic", email + ": " + transactionDetails);
    }

    public void withdraw(Long accountNumber, Double amount, String email, String userDetails) {
        Account account = getAccount(accountNumber);
        if (amount <= 0) throw new IllegalArgumentException("Withdrawal amount must be positive");
        if (account.getBalance() < amount) throw new IllegalArgumentException("Insufficient balance");
        account.setBalance(account.getBalance() - amount);
        accountRepository.save(account);
        String transactionDetails = "Withdrawal of " + amount + " from account " + accountNumber;
        if (userDetails != null && !userDetails.isEmpty()) {
            transactionDetails += " (Details: " + userDetails + ")";
        }
        kafkaTemplate.send("transaction-email-topic", email + ": " + transactionDetails);
    }

    public void transfer(Long fromAccount, Long toAccount, Double amount, String email, String userDetails) {
        withdraw(fromAccount, amount, email, userDetails);
        deposit(toAccount, amount, email, userDetails);
        String transactionDetails = "Transfer of " + amount + " from account " + fromAccount + " to " + toAccount;
        if (userDetails != null && !userDetails.isEmpty()) {
            transactionDetails += " (Details: " + userDetails + ")";
        }
        kafkaTemplate.send("transaction-email-topic", email + ": " + transactionDetails);
    }

}
