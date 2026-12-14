package com.bookstore.shared.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bookstore.shared.domain.DomainEvent;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class InMemoryEventBusTest {

  private record SomethingHappened(String what) implements DomainEvent {}

  private record SomethingElseHappened() implements DomainEvent {}

  private final InMemoryEventBus bus = new InMemoryEventBus();
  private final List<String> received = new ArrayList<>();

  @Test
  void deliversAnEventToEveryHandlerInTheOrderTheySubscribed() {
    bus.subscribe(SomethingHappened.class, event -> received.add("first " + event.what()));
    bus.subscribe(SomethingHappened.class, event -> received.add("second " + event.what()));

    bus.publish(new SomethingHappened("x"));

    assertEquals(List.of("first x", "second x"), received);
  }

  @Test
  void doesNotDeliverAnEventToHandlersOfAnotherType() {
    bus.subscribe(SomethingElseHappened.class, event -> received.add("wrong handler"));

    bus.publish(new SomethingHappened("x"));

    assertEquals(List.of(), received);
  }
}
