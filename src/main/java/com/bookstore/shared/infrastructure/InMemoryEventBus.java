package com.bookstore.shared.infrastructure;

import com.bookstore.shared.application.EventBus;
import com.bookstore.shared.domain.DomainEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Delivers events synchronously, in the same thread and in the order the handlers subscribed. That
 * keeps the order of the output stable, which the golden master relies on. See ADR 0006.
 */
public class InMemoryEventBus implements EventBus {

  private final List<Subscription<?>> subscriptions = new ArrayList<>();

  @Override
  public <E extends DomainEvent> void subscribe(Class<E> type, Consumer<E> handler) {
    subscriptions.add(new Subscription<>(type, handler));
  }

  @Override
  public void publish(DomainEvent event) {
    for (Subscription<?> subscription : subscriptions) {
      subscription.deliver(event);
    }
  }

  private record Subscription<E extends DomainEvent>(Class<E> type, Consumer<E> handler) {

    void deliver(DomainEvent event) {
      if (type.isInstance(event)) {
        handler.accept(type.cast(event));
      }
    }
  }
}
