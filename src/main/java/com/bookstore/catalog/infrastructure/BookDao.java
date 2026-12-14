package com.bookstore.catalog.infrastructure;

import com.bookstore.catalog.domain.Book;
import com.bookstore.shared.infrastructure.Database;

public class BookDao {

  private Database db = Database.getInstance();

  public void save(Book book) {
    db.save("books", book.getIsbn(), book);
  }

  public Book findByIsbn(String isbn) {
    return (Book) db.find("books", isbn);
  }
}
