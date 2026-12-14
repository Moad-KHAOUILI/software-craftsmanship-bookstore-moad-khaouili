package com.bookstore.waitlist.infrastructure;

import com.bookstore.catalog.application.CatalogService;
import com.bookstore.shared.domain.Isbn;
import com.bookstore.waitlist.application.BookListing;

/** Adapter: checks the catalog context for a book. */
public class CatalogBookListing implements BookListing {

  private final CatalogService catalog;

  /** Creates the adapter. */
  public CatalogBookListing(CatalogService catalog) {
    this.catalog = catalog;
  }

  @Override
  public boolean isListed(Isbn isbn) {
    return catalog.findBook(isbn).isPresent();
  }
}
