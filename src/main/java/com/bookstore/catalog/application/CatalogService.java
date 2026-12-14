package com.bookstore.catalog.application;

import com.bookstore.catalog.domain.Book;
import com.bookstore.catalog.infrastructure.BookDao;
import com.bookstore.inventory.application.InventoryService;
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
    double vat;
    if (country.equals("BE")) {
      vat = 0.21;
    } else if (country.equals("NL")) {
      vat = 0.21;
    } else if (country.equals("LU")) {
      vat = 0.17;
    } else if (country.equals("FR")) {
      vat = 0.20;
    } else if (country.equals("DE")) {
      vat = 0.19;
    } else if (country.equals("US")) {
      vat = 0.07;
    } else {
      vat = 0.21;
    }
    return Utils.round2(book.getPrice() * (1 + vat));
  }
}
