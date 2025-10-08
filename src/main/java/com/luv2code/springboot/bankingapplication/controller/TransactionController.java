package com.luv2code.springboot.bankingapplication.controller;


import com.itextpdf.text.DocumentException;
import com.luv2code.springboot.bankingapplication.entity.Transaction;
import com.luv2code.springboot.bankingapplication.service.impl.BankStatements;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.FileNotFoundException;
import java.util.List;

@RestController
@RequestMapping("/bankStatement")
@AllArgsConstructor
public class TransactionController {

    @Autowired
    private BankStatements bankStatements;

    @GetMapping
    public List<Transaction> generateBankStatements(@RequestParam String accountNumber,
                                                    @RequestParam String startDate,
                                                    @RequestParam String endDate) throws DocumentException, FileNotFoundException {
        return bankStatements.generateStatement(accountNumber, startDate, endDate);

    }
}
