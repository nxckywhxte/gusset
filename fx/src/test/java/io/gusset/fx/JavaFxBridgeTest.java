package io.gusset.fx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.gusset.core.Property;
import io.gusset.core.SimpleProperty;
import javafx.beans.property.SimpleStringProperty;
import org.junit.jupiter.api.Test;

class JavaFxBridgeTest {

  @Test
  void gussetPropertyIsObservableFromJavaFx() {
    Property<String> source = new SimpleProperty<>("a");
    JavaFxObservableValue<String> bridged = JavaFxObservableValue.of(source);
    String[] seen = new String[1];
    bridged.addListener((observable, oldValue, newValue) -> seen[0] = oldValue + "->" + newValue);

    source.set("b");

    assertEquals("b", bridged.getValue());
    assertEquals("a->b", seen[0]);
  }

  @Test
  void invalidationListenersAreNotified() {
    Property<String> source = new SimpleProperty<>("a");
    JavaFxObservableValue<String> bridged = JavaFxObservableValue.of(source);
    int[] fires = new int[1];
    bridged.addListener(observable -> fires[0]++);

    source.set("b");
    source.set("c");

    assertEquals(2, fires[0]);
  }

  @Test
  void javaFxPropertyIsObservableFromGusset() {
    SimpleStringProperty source = new SimpleStringProperty("x");
    GussetObservableValue<String> bridged = GussetObservableValue.of(source);
    String[] seen = new String[1];
    bridged.addListener((observable, oldValue, newValue) -> seen[0] = oldValue + "->" + newValue);

    source.set("y");

    assertEquals("y", bridged.get());
    assertEquals("x->y", seen[0]);
  }

  @Test
  void javaFxPropertyWritesThroughToGusset() {
    Property<String> source = new SimpleProperty<>("a");
    JavaFxProperty<String> bridged = new JavaFxProperty<>(source, "bean", "answer");

    bridged.setValue("b");

    assertEquals("b", source.get());
    assertEquals("b", bridged.getValue());
    assertEquals("bean", bridged.getBean());
    assertEquals("answer", bridged.getName());
  }

  @Test
  void javaFxChangeListenersSeeWritesDoneViaGusset() {
    Property<String> source = new SimpleProperty<>("a");
    JavaFxProperty<String> bridged = JavaFxProperty.of(source);
    String[] seen = new String[1];
    bridged.addListener((observable, oldValue, newValue) -> seen[0] = oldValue + "->" + newValue);

    source.set("z");

    assertEquals("a->z", seen[0]);
  }

  @Test
  void javaFxSourceDrivesGussetPropertyWhenBound() {
    Property<String> source = new SimpleProperty<>("a");
    JavaFxProperty<String> bridged = JavaFxProperty.of(source);
    SimpleStringProperty fxSource = new SimpleStringProperty("1");

    bridged.bind(fxSource);
    assertTrue(bridged.isBound());
    assertEquals("1", source.get());

    fxSource.set("2");
    assertEquals("2", source.get());
  }

  @Test
  void unbindStopsPropagation() {
    Property<String> source = new SimpleProperty<>("a");
    JavaFxProperty<String> bridged = JavaFxProperty.of(source);
    SimpleStringProperty fxSource = new SimpleStringProperty("1");
    bridged.bind(fxSource);

    bridged.unbind();
    assertFalse(bridged.isBound());
    fxSource.set("2");

    assertEquals("1", source.get());
  }

  @Test
  void unbindWithoutBindIsANoOp() {
    Property<String> source = new SimpleProperty<>("a");
    JavaFxProperty<String> bridged = JavaFxProperty.of(source);

    bridged.unbind();

    assertFalse(bridged.isBound());
  }

  @Test
  void bidirectionalBindingIsDeferred() {
    Property<String> source = new SimpleProperty<>("a");
    JavaFxProperty<String> bridged = JavaFxProperty.of(source);
    SimpleStringProperty other = new SimpleStringProperty("b");

    assertThrows(UnsupportedOperationException.class, () -> bridged.bindBidirectional(other));
  }
}
