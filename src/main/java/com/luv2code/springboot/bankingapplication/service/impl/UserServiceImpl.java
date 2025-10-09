package com.luv2code.springboot.bankingapplication.service.impl;

import com.luv2code.springboot.bankingapplication.config.JwtTokenProvider;
import com.luv2code.springboot.bankingapplication.dto.*;
import com.luv2code.springboot.bankingapplication.entity.Role;
import com.luv2code.springboot.bankingapplication.entity.User;
import com.luv2code.springboot.bankingapplication.repository.UserRepository;
import com.luv2code.springboot.bankingapplication.utils.AccounUtils;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.BigInteger;

@Service
@AllArgsConstructor
@NoArgsConstructor
public class UserServiceImpl implements UserService{

    @Autowired
    UserRepository userRepository;

    @Autowired
    EmailService emailService;

    @Autowired
    TransactionService transactionService;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    JwtTokenProvider jwtTokenProvider;

    @Override
    @Transactional
    public BankResponse createAccount(UserRequest userRequest) {
        //create an account --saving a new user into te database
        //check if user already has an account

        if(userRepository.existsByEmail(userRequest.getEmail())){
            return BankResponse.builder()
                    .responseCode(AccounUtils.ACCOUNT_EXISTS_CODE)
                    .responseMessage(AccounUtils.ACCOUNT_EXISTS_MESSAGE)
                    .accountInfo(null)
                    .build();
        }


        User newUser = User.builder()
                .firstName(userRequest.getFirstName())
                .lastName(userRequest.getLastName())
                .otherName(userRequest.getOtherName())
                .gender(userRequest.getGender())
                .address(userRequest.getAddress())
                .stateOfOrigin(userRequest.getStateOfOrigin())
                .accountNumber(AccounUtils.generateAccountNumber())
                .accountBalance(BigDecimal.ZERO)
                .email(userRequest.getEmail())
                .password(passwordEncoder.encode(userRequest.getPassword()))
                .phoneNumber(userRequest.getPhoneNumber())
                .alternativePhoneNumber(userRequest.getAlternativePhoneNumber())
                .status("ACTIVE")
                .role(Role.valueOf("ROLE_ADMIN"))
                .build();

        User savedUser = userRepository.save(newUser);

        //send email alert
        EmailDetails emailDetails = EmailDetails.builder()
                .recipe(savedUser.getEmail())
                .subject("ACCOUNT CREATION")
                .messageBody("Congratulations! Your account has been successfully created! \n Your Account Details:" +
                        "Account Name: "+ savedUser.getFirstName()+ " "+ savedUser.getLastName() + " " + savedUser.getOtherName() + "\nAccount Number: "+ savedUser.getAccountNumber())
                .build();
        emailService.sendEmailAlert(emailDetails);

        return BankResponse.builder()
                .responseCode(AccounUtils.ACCOUNT_CREATION_SUCCESS)
                .responseMessage(AccounUtils.ACCOUNT_CREATION_MESSAGE)
                .accountInfo(AccountInfo.builder()
                        .accountName(savedUser.getFirstName()+ " "+ savedUser.getLastName()+ " "+ savedUser.getOtherName())
                        .accountNumber(savedUser.getAccountNumber())
                        .accountBalance(savedUser.getAccountBalance())
                        .build())
                .build();
    }

    public BankResponse login(LoginDto loginDto){
        Authentication authentication;
        authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDto.getEmail(),loginDto.getPassword()));
                EmailDetails loginAlert = EmailDetails.builder()
                        .subject("You are logged in!")
                        .recipe(loginDto.getEmail())
                        .messageBody("You are logged into your account. If you did not initiate this request,  please contact your bank!!")
                        .build();

                emailService.sendEmailAlert(loginAlert);
                return BankResponse.builder()
                        .responseCode("Login Success")
                        .responseMessage(jwtTokenProvider.generateToken(authentication))
                        .build();
    }



    //balance Enquiry,name Enquiry, credit, debit, transfer
    @Override
    public BankResponse balanceEnquiry(EnquiryRequest enquiryRequest) {
        //check if the provided acc exists int the db
        boolean isAccountExist = userRepository.existsByAccountNumber(enquiryRequest.getAccountNumber());
        if(!isAccountExist){
            return BankResponse.builder()
                    .responseCode(AccounUtils.ACCOUNT_NOT_EXIST_CODE)
                    .responseMessage(AccounUtils.ACCOUNT_NOT_EXIST_MESSAGE)
                    .accountInfo(null)
                    .build();
        }
        User foundUser = userRepository.findByAccountNumber(enquiryRequest.getAccountNumber());
        return BankResponse.builder()
                .responseCode(AccounUtils.ACCOUNT_FOUND_CODE)
                .responseMessage(AccounUtils.ACCOUNT_FOUND_MESSAGE)
                .accountInfo(AccountInfo.builder()
                        .accountBalance(foundUser.getAccountBalance())
                        .accountNumber(foundUser.getAccountNumber())
                        .accountName(foundUser.getFirstName() + " " + foundUser.getLastName() + " " + foundUser.getOtherName())
                        .build())
                .build();
    }

    @Override
    public String nameEnquiry(EnquiryRequest enquiryRequest) {
        boolean isAccountExist = userRepository.existsByAccountNumber(enquiryRequest.getAccountNumber());
        if(!isAccountExist){
            return AccounUtils.ACCOUNT_NOT_EXIST_MESSAGE;
        }
        User foundUser = userRepository.findByAccountNumber(enquiryRequest.getAccountNumber());
        return foundUser.getFirstName() + " " + foundUser.getLastName() + " " + foundUser.getOtherName();
    }

    @Override
    @Transactional
    public BankResponse creditAccount(CreditDebitRequest request) {
        //checking if the acc exists
        boolean isAccountExist = userRepository.existsByAccountNumber(request.getAccountNumber());
        if(!isAccountExist){
            return BankResponse.builder()
                    .responseCode(AccounUtils.ACCOUNT_NOT_EXIST_CODE)
                    .responseMessage(AccounUtils.ACCOUNT_NOT_EXIST_MESSAGE)
                    .accountInfo(null)
                    .build();
        }
        User userToCredit = userRepository.findByAccountNumber(request.getAccountNumber());
        userToCredit.setAccountBalance(userToCredit.getAccountBalance().add(request.getAmount()));
        userRepository.save(userToCredit);

        //save transaction
        TransactionDto transactionDto = TransactionDto.builder()
                .accountNumber(userToCredit.getAccountNumber())
                .transactionType("CREDIT")
                .transactionAmount(request.getAmount())
                .build();

        transactionService.saveTransaction(transactionDto);

        return BankResponse.builder()
                .responseCode(AccounUtils.ACCOUNT_CREDITED_SUCCESS)
                .responseMessage(AccounUtils.ACCOUNT_CREDITED_MESSAGE)
                .accountInfo(AccountInfo.builder()
                        .accountName(userToCredit.getFirstName()+ " "+ userToCredit.getLastName() + " "+ userToCredit.getOtherName())
                        .accountBalance(userToCredit.getAccountBalance())
                        .accountNumber(request.getAccountNumber())
                        .build())
                .build();

    }

    @Override
    public BankResponse debitAccount(CreditDebitRequest request) {
        //check if the acc exists
        //check if the amount you inted to withdraw si not more than the current account

        boolean isAccountExist = userRepository.existsByAccountNumber(request.getAccountNumber());
        if(!isAccountExist){
            return BankResponse.builder()
                    .responseCode(AccounUtils.ACCOUNT_NOT_EXIST_CODE)
                    .responseMessage(AccounUtils.ACCOUNT_NOT_EXIST_MESSAGE)
                    .accountInfo(null)
                    .build();
        }
        User userToDebit = userRepository.findByAccountNumber(request.getAccountNumber());
        BigInteger availableBalance = userToDebit.getAccountBalance().toBigInteger();
        BigInteger debitAmount = request.getAmount().toBigInteger();

        if( availableBalance.intValue() < debitAmount.intValue()){
            return BankResponse.builder()
                    .responseCode(AccounUtils.INSUFFICIENT_BALANCE_CODE)
                    .responseMessage(AccounUtils.INSUFFICIENT_BALANCE_MESSAGE)
                    .accountInfo(null)
                    .build();
        }


        else{
            userToDebit.setAccountBalance(userToDebit.getAccountBalance().subtract(request.getAmount()));
            userRepository.save(userToDebit);

            //save transaction
            TransactionDto transactionDto = TransactionDto.builder()
                    .accountNumber(userToDebit.getAccountNumber())
                    .transactionType("DEBIT")
                    .transactionAmount(request.getAmount())
                    .build();

            transactionService.saveTransaction(transactionDto);

            return BankResponse.builder()
                    .responseCode(AccounUtils.ACCOUNT_DEBITED_SUCCESS)
                    .responseMessage(AccounUtils.ACCOUNT_DEBITED_MESSAGE)
                    .accountInfo(AccountInfo.builder()
                            .accountNumber(request.getAccountNumber())
                            .accountBalance(userToDebit.getAccountBalance())
                            .accountName(userToDebit.getFirstName() + " " + userToDebit.getLastName() + " " + userToDebit.getOtherName())
                            .build())
                    .build();
        }

    }
//transfer from account to account
    @Override
    public BankResponse transfer(TransferRequest transferRequest) {
        //get the amount to debit(check if exists)
        //check if the amount im debitting is not more than the current balance
        //debit the account
        //get the account to credit
        //credit the account
        boolean isDestinationAccountExists = userRepository.existsByAccountNumber(transferRequest.getDestinationAccountNumber());

        if(!isDestinationAccountExists){
            return BankResponse.builder()
                    .responseCode(AccounUtils.ACCOUNT_NOT_EXIST_CODE)
                    .responseMessage(AccounUtils.ACCOUNT_NOT_EXIST_MESSAGE)
                    .accountInfo(null)
                    .build();
        }
        User sourceAccount = userRepository.findByAccountNumber(transferRequest.getSourceAccountNumber());
        if(transferRequest.getAmount().compareTo(sourceAccount.getAccountBalance()) > 0 ){
            return BankResponse.builder()
                    .responseCode(AccounUtils.INSUFFICIENT_BALANCE_CODE)
                    .responseMessage(AccounUtils.INSUFFICIENT_BALANCE_MESSAGE)
                    .accountInfo(null)
                    .build();
        }

        sourceAccount.setAccountBalance(sourceAccount.getAccountBalance().subtract(transferRequest.getAmount()));
        String sourceUsername = sourceAccount.getFirstName() + " " + sourceAccount.getLastName() + " " + sourceAccount.getOtherName();
        userRepository.save(sourceAccount);
        EmailDetails debitAlert = EmailDetails.builder()
                .subject("DEBIT ALERT")
                .recipe(sourceAccount.getEmail())
                .messageBody("The sum of "+transferRequest.getAmount()+" has been deducted from your account. \n Your current balanace is "+sourceAccount.getAccountBalance())
                .build();

        emailService.sendEmailAlert(debitAlert);

        User destinationAccount = userRepository.findByAccountNumber(transferRequest.getDestinationAccountNumber());
        destinationAccount.setAccountBalance(destinationAccount.getAccountBalance().add(transferRequest.getAmount()));
        //String destinationUsername = destinationAccount.getFirstName() + " " + destinationAccount.getLastName() + " " + destinationAccount.getOtherName();
        userRepository.save(destinationAccount);
        EmailDetails creditAlert = EmailDetails.builder()
                .subject("CREDIT ALERT")
                .recipe(destinationAccount.getEmail())
                .messageBody("The sum of "+transferRequest.getAmount()+" has been send to your account from " + sourceUsername+".\n Your current balanace is "+destinationAccount.getAccountBalance())
                .build();

        emailService.sendEmailAlert(creditAlert);

        //save transaction
        TransactionDto transactionDto = TransactionDto.builder()
                .accountNumber(destinationAccount.getAccountNumber())
                .transactionType("CREDIT")
                .transactionAmount(transferRequest.getAmount())
                .build();

        transactionService.saveTransaction(transactionDto);

        return BankResponse.builder()
                .responseCode(AccounUtils.TRANSFER_SUCCSESSFUL_CODE)
                .responseMessage(AccounUtils.TRANSFER_SUCCSESSFUL_MESSAGE)
                .accountInfo(null)
                .build();
    }



    public static void main(String[] args){

        UserServiceImpl userService = new UserServiceImpl();
        System.out.println(userService.passwordEncoder.encode("1234"));
    }





}
