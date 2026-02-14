package com.example.accounts.service.impl;

import com.example.accounts.constats.AccountsConstants;
import com.example.accounts.dto.AccountsDto;
import com.example.accounts.dto.AccountsMsgDto;
import com.example.accounts.dto.CustomerDto;
import com.example.accounts.entity.Accounts;
import com.example.accounts.entity.Customer;
import com.example.accounts.exception.CustomerAlreadyExistsException;
import com.example.accounts.exception.ResourceNotFoundException;
import com.example.accounts.mapper.AccountsMapper;
import com.example.accounts.mapper.CustomerMapper;
import com.example.accounts.reository.AccountsRepository;
import com.example.accounts.reository.CustomerRepository;
import com.example.accounts.service.AccountsService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Random;

import static com.example.accounts.exception.CustomerAlreadyExistsException.CUSTOMER_ALREADY_EXISTS_BY_MOBILE_NUMBER_MESSAGE_TEMPLATE;

@Service
@RequiredArgsConstructor
public class AccountsServiceImpl implements AccountsService {

  private static final Logger LOGGER = LoggerFactory.getLogger(AccountsServiceImpl.class);

  private final AccountsRepository accountsRepository;
  private final CustomerRepository customerRepository;
  private final StreamBridge streamBridge;

  @Override
  @Transactional
  public void createAccount(CustomerDto customerDto) {
    boolean isCustomerExists = customerRepository.existsByMobileNumber(customerDto.getMobileNumber());
    if (isCustomerExists) {
      throw new CustomerAlreadyExistsException(CUSTOMER_ALREADY_EXISTS_BY_MOBILE_NUMBER_MESSAGE_TEMPLATE.formatted(customerDto.getMobileNumber()));
    }
    Customer customer = CustomerMapper.mapToCustomer(customerDto, new Customer());
    Customer savedCustomer = customerRepository.save(customer);
    Accounts savedAccount = accountsRepository.save(createNewAccount(savedCustomer));
    sendCommunication(savedAccount, savedCustomer);
  }

  private void sendCommunication(Accounts accounts, Customer customer) {
    AccountsMsgDto accountsMsgDto = new AccountsMsgDto(accounts.getAccountNumber(),
      customer.getName(), customer.getEmail(), customer.getMobileNumber());
    LOGGER.info("Sending Communication request for the details: {}", accountsMsgDto);
    var result = streamBridge.send("sendCommunication-out-0", accountsMsgDto);
    LOGGER.info("Is the Communication request successfully triggered?: {}", result);
  }

  @Override
  public CustomerDto fetchAccount(String mobileNumber) {
    Customer customer = customerRepository.findByMobileNumber(mobileNumber).orElseThrow(
      () -> new ResourceNotFoundException("Customer", "mobileNumber", mobileNumber));
    Accounts accounts = accountsRepository.findByCustomerId(customer.getCustomerId()).orElseThrow(
      () -> new ResourceNotFoundException("Account", "customerId", customer.getCustomerId().toString()));

    CustomerDto customerDto = CustomerMapper.mapToCustomerDto(customer, new CustomerDto());
    customerDto.setAccounts(AccountsMapper.mapToAccountsDto(accounts, new AccountsDto()));
    return customerDto;
  }

  @Override
  public boolean updateAccount(CustomerDto customerDto) {
    boolean isUpdated = false;
    AccountsDto accountsDto = customerDto.getAccounts();
    if (accountsDto != null) {
      Accounts accounts = accountsRepository.findById(accountsDto.getAccountNumber()).orElseThrow(
        () -> new ResourceNotFoundException("Account", "AccountNumber", accountsDto.getAccountNumber().toString())
      );
      AccountsMapper.mapToAccounts(accountsDto, accounts);
      accounts = accountsRepository.save(accounts);

      Long customerId = accounts.getCustomerId();
      Customer customer = customerRepository.findById(customerId).orElseThrow(
        () -> new ResourceNotFoundException("Customer", "CustomerID", customerId.toString())
      );
      CustomerMapper.mapToCustomer(customerDto, customer);
      customerRepository.save(customer);
      isUpdated = true;
    }
    return isUpdated;
  }

  @Override
  @Transactional
  public boolean deleteAccount(String mobileNumber) {
    Customer customer = customerRepository.findByMobileNumber(mobileNumber).orElseThrow
      (() -> new ResourceNotFoundException("Customer", "mobileNumber", mobileNumber));
    accountsRepository.deleteByCustomerId(customer.getCustomerId());
    customerRepository.deleteById(customer.getCustomerId());
    return true;
  }

  @Override
  public boolean updateCommunicationStatus(Long accountNumber) {
    boolean isUpdated = false;
    if (accountNumber != null) {
      Accounts accounts = accountsRepository.findById(accountNumber).orElseThrow(
        () -> new ResourceNotFoundException("Account", "AccountNumber", accountNumber.toString())
      );
      accounts.setCommunicationSw(true);
      accountsRepository.save(accounts);
      isUpdated = true;
    }
    return isUpdated;
  }

  /**
   * Create Accounts for new Customer
   *
   * @param customer - Customer Object
   * @return the new account details
   */
  private Accounts createNewAccount(Customer customer) {
    Accounts newAccount = new Accounts();
    newAccount.setCustomerId(customer.getCustomerId());
    long randomAccNumber = 1000000000L + new Random().nextInt(900000000);

    newAccount.setAccountNumber(randomAccNumber);
    newAccount.setAccountType(AccountsConstants.SAVINGS);
    newAccount.setBranchAddress(AccountsConstants.ADDRESS);
    return newAccount;
  }

}
