package com.example.accounts.service.impl;

import com.example.accounts.dto.AccountsDto;
import com.example.accounts.dto.CardsDto;
import com.example.accounts.dto.CustomerDetailsDto;
import com.example.accounts.dto.LoansDto;
import com.example.accounts.entity.Accounts;
import com.example.accounts.entity.Customer;
import com.example.accounts.exception.ResourceNotFoundException;
import com.example.accounts.mapper.AccountsMapper;
import com.example.accounts.mapper.CustomerMapper;
import com.example.accounts.reository.AccountsRepository;
import com.example.accounts.reository.CustomerRepository;
import com.example.accounts.service.CustomersService;
import com.example.accounts.service.client.CardsFeignClient;
import com.example.accounts.service.client.LoansFeignClient;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * If you have exception: Could not autowire
 * don't worry, check ->
 * <a href="https://docs.spring.io/spring-cloud-openfeign/docs/current/reference/html/#feign-and-primary">Feign and @Primary</a>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomersServiceImpl implements CustomersService {

  private final CardsFeignClient cardsFeignClient;
  private final LoansFeignClient loansFeignClient;
  private final CustomerRepository customerRepository;
  private final AccountsRepository accountsRepository;

  @Override
  public CustomerDetailsDto fetchCustomerDetails(String mobileNumber, String correlationId) {
    Customer customer = customerRepository.findByMobileNumber(mobileNumber)
      .orElseThrow(() -> new ResourceNotFoundException("Customer", "mobileNumber", mobileNumber));
    Accounts accounts = accountsRepository.findByCustomerId(customer.getCustomerId())
      .orElseThrow(() -> new ResourceNotFoundException("Accounts", "customerId", customer.getCustomerId().toString()));

    CustomerDetailsDto customerDetailsDto =
      CustomerMapper.mapToCustomerDetailsDto(customer, new CustomerDetailsDto());
    customerDetailsDto.setAccountsDto(AccountsMapper.mapToAccountsDto(accounts, new AccountsDto()));

    CompletableFuture<ResponseEntity<LoansDto>> loansFuture =
      CompletableFuture.supplyAsync(() -> loansFeignClient.fetchLoanDetails(correlationId, mobileNumber))
        .completeOnTimeout(ResponseEntity.of(Optional.empty()), 1, TimeUnit.SECONDS);

    CompletableFuture<ResponseEntity<CardsDto>> cardsFuture =
      CompletableFuture.supplyAsync(() -> cardsFeignClient.fetchCardDetails(correlationId, mobileNumber))
        .completeOnTimeout(ResponseEntity.of(Optional.empty()), 1, TimeUnit.SECONDS);

    loansFuture.thenAccept(loansResponse -> {
      if (loansResponse != null && loansResponse.getBody() != null) {
        customerDetailsDto.setLoansDto(loansResponse.getBody());
      }
    });

    cardsFuture.thenAccept(cardsResponse -> {
      if (cardsResponse != null && cardsResponse.getBody() != null) {
        customerDetailsDto.setCardsDto(cardsResponse.getBody());
      }
    });

    CompletableFuture.allOf(loansFuture, cardsFuture).join();

    return customerDetailsDto;
  }

}