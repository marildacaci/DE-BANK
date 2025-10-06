package com.luv2code.springboot.bankingapplication.repository;

import com.luv2code.springboot.bankingapplication.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, String> {
}
