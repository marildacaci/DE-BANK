package com.luv2code.springboot.bankingapplication.controller;

import com.luv2code.springboot.bankingapplication.dto.*;
import com.luv2code.springboot.bankingapplication.service.impl.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
//controller
@RestController
@RequestMapping("/api/user")
@Tag(name = "User Account Managments APIs")
public class UserController {

    @Autowired
    UserService userService;


    @Operation(
            summary = "Create New User Account",
            description = "Creating a new user and assigning an account ID"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Http Status 201 CREATED"
    )
    @PostMapping
    public BankResponse createAccount(@RequestBody UserRequest userRequest) {
        return userService.createAccount(userRequest);
    }

    @PostMapping("/login")
    public BankResponse login(@RequestBody LoginDto loginDto){
        return userService.login(loginDto);
    }


    @Operation(
            summary = "Balance Enquiry",
            description = "Givem an account number,check how much the user has"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Http Status 200 SUCCSESS"
    )
    @GetMapping("/balanceEnquiry")
    public BankResponse getBalanceEnquiry(@RequestBody EnquiryRequest enquiryRequest) {
        return userService.balanceEnquiry(enquiryRequest);
    }



    @Operation(
            summary = "Name Enquiry",
            description = "Get the account holder's name for a given account number"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Name retrieved successfully"
    )
    @GetMapping("/nameEnquiry")
    public String getNameEnquiry(@RequestBody EnquiryRequest enquiryRequest) {
        return userService.nameEnquiry(enquiryRequest);
    }



    @Operation(
            summary = "Credit Account",
            description = "Add funds to a user's account"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Account credited successfully"
    )
    @PostMapping("/credit")
    public BankResponse credit(@RequestBody CreditDebitRequest request) {
        return userService.creditAccount(request);
    }



    @Operation(
            summary = "Debit Account",
            description = "Withdraw funds from a user's account"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Account debited successfully"
    )
    @PostMapping("/debit")
    public BankResponse debit(@RequestBody CreditDebitRequest request) {
        return userService.debitAccount(request);
    }



    @Operation(
            summary = "Transfer Funds",
            description = "Transfer funds from one account to another"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Transfer completed successfully"
    )
    @PostMapping("/transfer")
    public BankResponse transfer(@RequestBody TransferRequest request) {
        return userService.transfer(request);
    }
}

