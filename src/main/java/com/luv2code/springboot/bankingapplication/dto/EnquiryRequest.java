package com.luv2code.springboot.bankingapplication.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
//generate getters setters to strinh DATA ANNOTATIONS
@Data
@NoArgsConstructor
@AllArgsConstructor

public class EnquiryRequest {

    private String accountNumber;

}
