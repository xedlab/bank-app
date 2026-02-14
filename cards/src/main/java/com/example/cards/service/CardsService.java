package com.example.cards.service;

import com.example.cards.dto.CardsDto;
import com.example.cards.entity.Cards;

public interface CardsService {

  /**
   * Create Card for Customer by mobile number
   *
   * @param mobileNumber - Mobile Number of the Customer
   */
  void createCard(String mobileNumber);

  /**
   * Fetch {@link CardsDto} by Customer mobile number
   *
   * @param mobileNumber - Input Customer's mobile number
   * @return {@link Cards} Details based on given mobileNumber
   */
  CardsDto fetchCard(String mobileNumber);

  /**
   * Update {@link Cards} based on given {@link CardsDto}
   *
   * @param cardsDto - CardsDto Object
   * @return boolean indicating if the update of card details is successful or not
   */
  boolean updateCard(CardsDto cardsDto);

  /**
   * Delete {@link Cards} by mobileNumber
   *
   * @param mobileNumber - Input Mobile Number
   * @return boolean indicating if the delete of card details is successful or not
   */
  boolean deleteCard(String mobileNumber);

}
