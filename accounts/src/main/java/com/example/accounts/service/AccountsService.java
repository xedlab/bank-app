package com.example.accounts.service;

import com.example.accounts.dto.CustomerDto;
import com.example.accounts.entity.Customer;

public interface AccountsService {

  /**
   * Create {@link Customer} object by {@link CustomerDto}
   *
   * @param customerDto - customerDto Object
   */
  void createAccount(CustomerDto customerDto);

  /**
   * Fetch CustomerDto by customer mobile number
   *
   * @param mobileNumber - Input Mobile Number
   * @return Customer Details based on a given mobile number
   */
  CustomerDto fetchAccount(String mobileNumber);

  /**
   * Update {@link Customer} by new {@link CustomerDto}
   *
   * @param customerDto - {@link CustomerDto} Object
   * @return boolean indicating if the update of Account details is successful or not
   */
  boolean updateAccount(CustomerDto customerDto);

  /**
   * Delete {@link com.example.accounts.entity.Accounts} by mobile number
   *
   * @param mobileNumber - Input Mobile Number
   * @return boolean indicating if the delete of Account details is successful or not
   */
  boolean deleteAccount(String mobileNumber);


  /**
   * @param accountNumber - Input Account number
   * @return boolean indicating if the update of communication status is successful or not
   */
  boolean updateCommunicationStatus(Long accountNumber);
}
