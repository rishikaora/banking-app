package com.example.bank.controller;


import com.example.bank.dto.CreateAccountRequest;
import com.example.bank.dto.TransactionRequest;
import com.example.bank.entity.Account;

import com.example.bank.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    @Autowired
    private AccountService accountService;

    @PostMapping("/createaccount")
    public ResponseEntity<String> createAccount(@Valid @RequestBody CreateAccountRequest request) {
        accountService.createAccount(request.getUserId(), request.getEmail());
        return ResponseEntity.ok("Account created successfully");
    }

    @GetMapping("/getaccount/{accountNumber}")
    public ResponseEntity<Account> getAccount(@PathVariable Long accountNumber) {
        return ResponseEntity.ok(accountService.getAccount(accountNumber));
    }

    @GetMapping("/getuseraccounts/{userId}")
    public ResponseEntity<List<Account>> getUserAccounts(@PathVariable Long userId) {
        return ResponseEntity.ok(accountService.getUserAccounts(userId));
    }

    @GetMapping("/getbalance/{accountNumber}")
    public ResponseEntity<Double> getBalance(@PathVariable Long accountNumber) {
        return ResponseEntity.ok(accountService.getBalance(accountNumber));
    }

    @PostMapping("/deposit/{accountNumber}")
    public ResponseEntity<String> deposit(@PathVariable Long accountNumber, @Valid @RequestBody TransactionRequest request) {
        accountService.deposit(accountNumber, request.getAmount(), request.getEmail(), request.getDetails());
        return ResponseEntity.ok("Deposit successful");
    }

    @PostMapping("/withdraw/{accountNumber}")
    public ResponseEntity<String> withdraw(@PathVariable Long accountNumber, @Valid @RequestBody TransactionRequest request) {
        accountService.withdraw(accountNumber, request.getAmount(), request.getEmail(), request.getDetails());
        return ResponseEntity.ok("Withdrawal successful");
    }

    @PostMapping("/transfer/{fromAccount}/{toAccount}")
    public ResponseEntity<String> transfer(@PathVariable Long fromAccount, @PathVariable Long toAccount, @Valid @RequestBody TransactionRequest request) {
        accountService.transfer(fromAccount, toAccount, request.getAmount(), request.getEmail(), request.getDetails());
        return ResponseEntity.ok("Transfer successful");
    }

}
