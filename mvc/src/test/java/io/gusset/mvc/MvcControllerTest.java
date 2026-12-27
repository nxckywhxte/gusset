package io.gusset.mvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.gusset.core.Property;
import io.gusset.core.SimpleProperty;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class MvcControllerTest {

  @Test
  void attachRendersCurrentStateImmediately() {
    Property<String> model = new SimpleProperty<>("initial");
    List<String> rendered = new ArrayList<>();
    MvcController<String> controller = new MvcController<>(model, rendered::add);

    controller.attach();

    assertEquals(List.of("initial"), rendered);
    assertTrue(controller.isAttached());
  }

  @Test
  void stateChangesAreRendered() {
    Property<String> model = new SimpleProperty<>("initial");
    List<String> rendered = new ArrayList<>();
    MvcController<String> controller = new MvcController<>(model, rendered::add);
    controller.attach();

    model.set("first");
    model.set("second");

    assertEquals(List.of("initial", "first", "second"), rendered);
  }

  @Test
  void detachStopsRendering() {
    Property<String> model = new SimpleProperty<>("initial");
    List<String> rendered = new ArrayList<>();
    MvcController<String> controller = new MvcController<>(model, rendered::add);
    controller.attach();

    controller.detach();
    model.set("after");

    assertEquals(List.of("initial"), rendered);
    assertFalse(controller.isAttached());
  }

  @Test
  void doubleAttachDoesNotDuplicateListeners() {
    Property<String> model = new SimpleProperty<>("initial");
    List<String> rendered = new ArrayList<>();
    MvcController<String> controller = new MvcController<>(model, rendered::add);

    controller.attach();
    controller.attach();
    model.set("x");

    assertEquals(List.of("initial", "initial", "x"), rendered);
  }

  @Test
  void detachWithoutAttachIsANoOp() {
    Property<String> model = new SimpleProperty<>("a");
    MvcController<String> controller = new MvcController<>(model, state -> {});

    controller.detach();

    assertFalse(controller.isAttached());
  }

  @Test
  @SuppressWarnings("DataFlowIssue") // deliberate null: the test asserts the guard rejects it
  void rejectsNullState() {
    MvcView<String> view = state -> {};

    assertThrows(NullPointerException.class, () -> new MvcController<>(null, view));
  }

  @Test
  @SuppressWarnings("DataFlowIssue") // deliberate null: the test asserts the guard rejects it
  void rejectsNullView() {
    Property<String> model = new SimpleProperty<>("a");

    assertThrows(NullPointerException.class, () -> new MvcController<>(model, null));
  }
}
