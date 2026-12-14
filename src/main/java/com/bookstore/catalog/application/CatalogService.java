package com.bookstore.catalog.application;

import com.bookstore.catalog.domain.Book;
import com.bookstore.catalog.infrastructure.BookDao;
import com.bookstore.inventory.application.InventoryService;
import com.bookstore.shared.domain.Country;
import com.bookstore.shared.infrastructure.Logger;
import com.bookstore.shared.infrastructure.Utils;

public class CatalogService {

  private BookDao bookDao = new BookDao();
  private InventoryService inventoryService = new InventoryService();
  private Logger logger = Logger.getInstance();

  public void addBook(Book book) {
    if (!Utils.isValidIsbn(book.getIsbn())) {
      throw new RuntimeException("invalid isbn: " + book.getIsbn());
    }
    if (book.getPrice() < 0) {
      throw new RuntimeException("price cannot be negative");
    }
    bookDao.save(book);
    inventoryService.createStockItem(book.getIsbn(), book.getStock());
    logger.log("added article " + book.getIsbn() + " to the catalog");
  }

  public Book getBook(String isbn) {
    return bookDao.findByIsbn(isbn);
  }

  public double getPriceWithVat(String isbn, String country) {
    Book book = bookDao.findByIsbn(isbn);
    double vat = new Country(country).vatRate();
    return Utils.round2(book.getPrice() * (1 + vat));
  }
}
