package io.gusset.mvvm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SimpleCommandTest {

  @Test
  void executeRunsTheActionWhenEnabled() {
    int[] runs = new int[1];
    SimpleCommand command = SimpleCommand.of(() -> runs[0]++);
    command.execute();
    assertEquals(1, runs[0]);
  }

  @Test
  void executeThrowsWhenDisabled() {
    SimpleCommand command = SimpleCommand.of(() -> {});
    command.setEnabled(false);

    assertThrows(IllegalStateException.class, command::execute);
  }

  @Test
  void canExecuteReflectsTheFlag() {
    SimpleCommand command = SimpleCommand.of(() -> {});

    assertTrue(command.canExecute().get());
    command.setEnabled(false);
    assertEquals(false, command.canExecute().get());
  }

  @Test
  void canExecuteNotifiesListeners() {
    SimpleCommand command = SimpleCommand.of(() -> {});
    List<String> seen = new ArrayList<>();
    command
        .canExecute()
        .addListener((observable, oldValue, newValue) -> seen.add(oldValue + "->" + newValue));

    command.setEnabled(false);
    command.setEnabled(true);
    command.setEnabled(true);

    assertEquals(List.of("true->false", "false->true"), seen);
  }
}
