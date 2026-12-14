package com.bookstore.catalog.domain;

import com.bookstore.shared.domain.Isbn;
import java.util.Optional;

/** The books in the catalog. Implemented outside the domain. */
public interface BookRepository {

  /** Adds a book, or replaces the book with the same ISBN. */
  void save(Book book);

  /** Finds the book with this ISBN, if the catalog has it. */
  Optional<Book> findByIsbn(Isbn isbn);
}
