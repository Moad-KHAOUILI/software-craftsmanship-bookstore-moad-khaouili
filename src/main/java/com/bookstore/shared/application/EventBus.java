package com.bookstore.shared.application;

import com.bookstore.shared.domain.DomainEvent;
import java.util.List;
import java.util.function.Consumer;

/**
 * Delivers domain events from the context that raised them to the contexts that react to them, so
 * the publisher does not know who is listening (Observer pattern).
 */
public interface EventBus {

  /**
   * Registers a reaction to one type of event. Reactions run in the order they were registered.
   *
   * @param type the class of event to react to
   * @param handler what to do with each event of that type
   * @param <E> the type of event
   */
  <E extends DomainEvent> void subscribe(Class<E> type, Consumer<E> handler);

  /** Delivers one event to every handler subscribed to its type. */
  void publish(DomainEvent event);

  /** Delivers several events, in order. */
  default void publishAll(List<DomainEvent> events) {
    events.forEach(this::publish);
  }
}
