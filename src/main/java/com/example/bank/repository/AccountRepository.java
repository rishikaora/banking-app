package com.example.bank.repository;

import com.example.bank.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author Rishika
 **/
public interface AccountRepository extends JpaRepository<Account, Long>{

}
