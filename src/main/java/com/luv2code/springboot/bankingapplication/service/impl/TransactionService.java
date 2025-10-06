package com.luv2code.springboot.bankingapplication.service.impl;

import com.luv2code.springboot.bankingapplication.dto.TransactionDto;

public interface TransactionService {


    void saveTransaction(TransactionDto transactionDto);
}
