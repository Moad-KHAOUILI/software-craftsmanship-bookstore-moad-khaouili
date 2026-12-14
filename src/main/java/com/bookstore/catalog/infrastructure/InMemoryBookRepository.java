package com.bookstore.catalog.infrastructure;

import com.bookstore.catalog.domain.Book;
import com.bookstore.catalog.domain.BookRepository;
import com.bookstore.shared.domain.Isbn;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Keeps the catalog in memory. */
public class InMemoryBookRepository implements BookRepository {

  private final Map<Isbn, Book> books = new LinkedHashMap<>();

  @Override
  public void save(Book book) {
    books.put(book.isbn(), book);
  }

  @Override
  public Optional<Book> findByIsbn(Isbn isbn) {
    return Optional.ofNullable(books.get(isbn));
  }
}
