package com.example.accounts.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class CustomerAlreadyExistsException extends RuntimeException {

  public static String CUSTOMER_ALREADY_EXISTS_BY_MOBILE_NUMBER_MESSAGE_TEMPLATE
    = "Customer already registered with given mobileNumber: %s";

  public CustomerAlreadyExistsException(String message) {
    super(message);
  }

}
