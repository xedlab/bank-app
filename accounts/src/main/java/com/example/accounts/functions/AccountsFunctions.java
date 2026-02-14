package com.example.accounts.functions;

import com.example.accounts.service.AccountsService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Consumer;

@Configuration
@RequiredArgsConstructor
public class AccountsFunctions {

  private static final Logger LOGGER = LoggerFactory.getLogger(AccountsFunctions.class);

  private final AccountsService accountsService;

  @Bean
  public Consumer<Long> updateCommunication() {
    return accountNumber -> {
      LOGGER.info("Updating Communication status for the account number: {}", accountNumber);
      accountsService.updateCommunicationStatus(accountNumber);
    };
  }

}