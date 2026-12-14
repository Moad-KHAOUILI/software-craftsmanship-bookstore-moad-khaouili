package com.bookstore.catalog.application;

import com.bookstore.catalog.domain.Book;
import com.bookstore.catalog.domain.BookAddedToCatalog;
import com.bookstore.catalog.domain.BookRepository;
import com.bookstore.shared.application.EventBus;
import com.bookstore.shared.application.Logger;
import com.bookstore.shared.domain.Country;
import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.Isbn;
import com.bookstore.shared.domain.Money;
import java.util.Optional;

/** Use cases of the catalog: adding books and looking up their prices. */
public class CatalogService {

  private final BookRepository books;
  private final EventBus events;
  private final Logger logger;

  /**
   * Creates the service.
   *
   * @param books where the books are kept
   * @param events where BookAddedToCatalog is published
   * @param logger the operations log
   */
  public CatalogService(BookRepository books, EventBus events, Logger logger) {
    this.books = books;
    this.events = events;
    this.logger = logger;
  }

  /**
   * Adds a book to the catalog and publishes BookAddedToCatalog, so the warehouse can register the
   * first delivery.
   *
   * @param book the book
   * @param initialStock the number of copies delivered with it
   */
  public void addBook(Book book, int initialStock) {
    books.save(book);
    events.publish(new BookAddedToCatalog(book.isbn(), initialStock));
    logger.log("added article " + book.isbn() + " to the catalog");
  }

  /** Finds a book, if the catalog has it. */
  public Optional<Book> findBook(Isbn isbn) {
    return books.findByIsbn(isbn);
  }

  /**
   * Returns a book.
   *
   * @throws DomainException if the catalog does not have it
   */
  public Book book(Isbn isbn) {
    return books.findByIsbn(isbn).orElseThrow(() -> new DomainException("unknown article " + isbn));
  }

  /**
   * Returns the price of a book including the VAT of a country, rounded to cents.
   *
   * @throws DomainException if the catalog does not have the book
   */
  public Money priceWithVat(Isbn isbn, Country country) {
    return book(isbn).price().times(1 + country.vatRate()).rounded();
  }
}
