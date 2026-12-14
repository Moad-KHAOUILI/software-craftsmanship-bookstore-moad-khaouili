package com.bookstore.catalog.domain;

import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.Isbn;
import com.bookstore.shared.domain.Money;

/**
 * A title the bookstore sells. Aggregate root of the catalog: it knows what the book is and what it
 * costs. How many copies are in the warehouse is not its business; Inventory keeps that.
 */
public class Book {

  private final Isbn isbn;
  private final String title;
  private final String author;
  private final String genre;
  private final Money listPrice;
  private final int weightGrams;
  private final PriceRule priceRule;

  /**
   * Creates a book.
   *
   * @param isbn the ISBN that identifies the book
   * @param title the title
   * @param author the author
   * @param genre the genre, such as TECH
   * @param listPrice the list price excluding VAT
   * @param weightGrams the weight of one copy, used for the shipping cost
   * @param priceRule the rule that turns the list price into the selling price
   * @throws DomainException if the list price is negative
   */
  public Book(
      Isbn isbn,
      String title,
      String author,
      String genre,
      Money listPrice,
      int weightGrams,
      PriceRule priceRule) {
    if (listPrice.isNegative()) {
      throw new DomainException("price cannot be negative");
    }
    this.isbn = isbn;
    this.title = title;
    this.author = author;
    this.genre = genre;
    this.listPrice = listPrice;
    this.weightGrams = weightGrams;
    this.priceRule = priceRule;
  }

  /** Returns the selling price excluding VAT, after any discount; not rounded. */
  public Money price() {
    return priceRule.apply(listPrice);
  }

  public Isbn isbn() {
    return isbn;
  }

  public String title() {
    return title;
  }

  public String author() {
    return author;
  }

  public String genre() {
    return genre;
  }

  public Money listPrice() {
    return listPrice;
  }

  public int weightGrams() {
    return weightGrams;
  }
}
