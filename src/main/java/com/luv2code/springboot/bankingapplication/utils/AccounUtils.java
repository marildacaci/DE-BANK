package com.luv2code.springboot.bankingapplication.utils;

import java.time.Year;

public class AccounUtils {
    //acc already exists --001
    //acc succsessfully created --002
    //problem accured --003
    public static final String ACCOUNT_EXISTS_CODE="001";
    public static final String ACCOUNT_EXISTS_MESSAGE="This user already exists!";
    public static final String ACCOUNT_CREATION_SUCCESS="002";
    public static final String ACCOUNT_CREATION_MESSAGE="Account has been successfully created!";
    public static final String ACCOUNT_NOT_EXIST_CODE="003";
    public static final String ACCOUNT_NOT_EXIST_MESSAGE="Account does not exist!";
    public static final String ACCOUNT_FOUND_CODE="004";
    public static final String ACCOUNT_FOUND_MESSAGE="Account has been found!";
    public static final String ACCOUNT_CREDITED_SUCCESS="005";
    public static final String ACCOUNT_CREDITED_MESSAGE="Account has been credited!";
    public static final String INSUFFICIENT_BALANCE_CODE="006";
    public static final String INSUFFICIENT_BALANCE_MESSAGE="Insufficient balance";
    public static final String ACCOUNT_DEBITED_SUCCESS="007";
    public static final String ACCOUNT_DEBITED_MESSAGE="Account has been successfully debited!";
    public static final String TRANSFER_SUCCSESSFUL_CODE="008";
    public static final String TRANSFER_SUCCSESSFUL_MESSAGE="Transfer Successful";

    public static String generateAccountNumber(){

        //to get random number for account number
        //2025 * randomSixDigits
        Year currentYear = Year.now();
        int min = 100000;
        int max = 999999;

        //generate random number form min to max
        int randomNumber = (int) Math.floor(Math.random() * (max-min +1) + min);

        //convert the current and random number to String , and concatenate them
        String year = String.valueOf(currentYear);
        String randomNum = String.valueOf(randomNumber);
        StringBuilder accountNumber = new StringBuilder();

        return accountNumber.append(year).append(randomNum).toString();

    }

}
