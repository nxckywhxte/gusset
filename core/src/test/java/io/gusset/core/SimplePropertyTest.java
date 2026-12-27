package io.gusset.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Test;

class SimplePropertyTest {

  @Test
  void getReturnsInitialValue() {
    SimpleProperty<String> property = new SimpleProperty<>("hello");
    assertEquals("hello", property.get());
  }

  @Test
  void setNotifiesListenersWithOldAndNewValues() {
    SimpleProperty<String> property = new SimpleProperty<>("a");
    List<String> seen = new ArrayList<>();
    property.addListener((observable, oldValue, newValue) -> seen.add(oldValue + "->" + newValue));

    property.set("b");

    assertEquals(List.of("a->b"), seen);
  }

  @Test
  void setToEqualValueDoesNotNotify() {
    SimpleProperty<String> property = new SimpleProperty<>("a");
    List<String> seen = new ArrayList<>();
    property.addListener((observable, oldValue, newValue) -> seen.add(newValue));

    property.set("a");

    assertEquals(List.of(), seen);
  }

  @Test
  void removedListenerIsNotNotified() {
    SimpleProperty<String> property = new SimpleProperty<>("a");
    List<String> seen = new ArrayList<>();
    ChangeListener<String> listener = (observable, oldValue, newValue) -> seen.add(newValue);
    property.addListener(listener);

    property.removeListener(listener);
    property.set("b");

    assertEquals(List.of(), seen);
  }

  @Test
  void listenerMayRemoveItselfDuringNotification() {
    SimpleProperty<String> property = new SimpleProperty<>("a");
    List<String> seen = new ArrayList<>();
    property.addListener(
        new ChangeListener<>() {
          @Override
          public void changed(
              @NonNull ObservableValue<? extends String> o,
              @NonNull String oldValue,
              @NonNull String newValue) {
            seen.add(newValue);
            o.removeListener(this);
          }
        });

    property.set("b");
    property.set("c");

    assertEquals(List.of("b"), seen);
  }

  @Test
  @SuppressWarnings("NullAway")
  void nullInitialValueIsRejected() {
    assertThrows(NullPointerException.class, () -> new SimpleProperty<String>(null));
  }
}
