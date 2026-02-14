package com.example.accounts.service;

import com.example.accounts.dto.CustomerDetailsDto;

public interface CustomersService {

  /**
   * Fetch All Customer Details from other services
   *
   * @param mobileNumber - Input Customer's mobile number
   * @param correlationId - Input correlationId for debug
   * @return Details based on given mobileNumber
   */
  CustomerDetailsDto fetchCustomerDetails(String mobileNumber, String correlationId);

}
