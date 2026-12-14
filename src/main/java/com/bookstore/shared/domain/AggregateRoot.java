package com.bookstore.shared.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Base class of an aggregate root that raises domain events. The aggregate records what happened;
 * the application service publishes the events once the aggregate has been saved, so no subscriber
 * reacts to a change that was never stored.
 */
public abstract class AggregateRoot {

  private final List<DomainEvent> events = new ArrayList<>();

  /** Records an event, to be published after this aggregate is saved. */
  protected void raise(DomainEvent event) {
    events.add(event);
  }

  /** Returns the events recorded since the last call, and forgets them. */
  public List<DomainEvent> pullEvents() {
    List<DomainEvent> pulled = List.copyOf(events);
    events.clear();
    return pulled;
  }
}
