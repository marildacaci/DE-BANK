package com.luv2code.springboot.bankingapplication.service.impl;

import com.luv2code.springboot.bankingapplication.dto.TransactionDto;
import com.luv2code.springboot.bankingapplication.entity.Transaction;
import com.luv2code.springboot.bankingapplication.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TransactionServiceImpl implements TransactionService{

    @Autowired
    TransactionRepository transactionRepository;

    @Override
    public void saveTransaction(TransactionDto transactionDto) {
        Transaction transaction = Transaction.builder()
                .transactionType(transactionDto.getTransactionType())
                .accountNumber(transactionDto.getAccountNumber())
                .transactionAmount(transactionDto.getTransactionAmount())
                .status("SUCCSESS")
                .build();
        transactionRepository.save(transaction);
        System.out.println("Transaction saved successfully");

    }
}
