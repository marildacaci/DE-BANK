package com.luv2code.springboot.bankingapplication.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionDto {

    private String transactionType;
    private BigDecimal transactionAmount;
    private String accountNumber;
    private String status;

}
