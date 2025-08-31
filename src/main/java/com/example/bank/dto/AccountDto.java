package com.example.bank.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author Rishika
 **/

@Data
@AllArgsConstructor
public class AccountDto {

    private Long id;
    private String accountHolderName;
    private double balance;
}
