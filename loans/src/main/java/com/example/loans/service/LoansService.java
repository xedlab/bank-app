package com.example.loans.service;

import com.example.loans.dto.LoansDto;
import com.example.loans.entity.Loans;

public interface LoansService {

    /**
     * Create Loans by customer mobile number
     *
     * @param mobileNumber - Mobile number of the customer
     */
    void createLoan(String mobileNumber);

    /**
     * Fetch LoansDto by customer mobile number
     *
     * @param mobileNumber Input mobile number
     * @return Loan Details based on a given mobile number
     */
    LoansDto fetchLoan(String mobileNumber);

    /**
     * Update {@link Loans} by new {@link LoansDto}
     *
     * @param loansDto - {@link LoansDto} Object
     * @return boolean indicating if the update of card details is successful or not
     */
    boolean updateLoan(LoansDto loansDto);

    /**
     * Delete {@link Loans} by customer mobile number
     *
     * @param mobileNumber - Input Mobile Number
     * @return boolean indicating if the delete of loan details is successful or not
     */
    boolean deleteLoan(String mobileNumber);

}
