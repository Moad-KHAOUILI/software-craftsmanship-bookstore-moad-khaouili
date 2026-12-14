package com.bookstore.shared.domain;

/**
 * Something that happened in one bounded context and that other contexts may react to. Named in the
 * past tense; it carries the data the reactions need, so a subscriber never has to reach back into
 * the aggregate that raised it.
 */
public interface DomainEvent {}
