package io.gusset.mvvm;

import io.gusset.core.ObservableValue;
import io.gusset.core.Property;
import io.gusset.core.SimpleProperty;
import java.util.Objects;

/**
 * A straightforward {@link Command}: a runnable action plus an explicitly managed readiness flag.
 * View models flip the flag as their state changes; the command itself stays free of any UI toolkit
 * knowledge.
 */
public final class SimpleCommand implements Command {

  private final Property<Boolean> enabled = new SimpleProperty<>(true);
  private final Runnable action;

  public SimpleCommand(Runnable action) {
    this.action = Objects.requireNonNull(action, "action");
  }

  public static SimpleCommand of(Runnable action) {
    return new SimpleCommand(action);
  }

  /** Updates readiness. Observers of {@link #canExecute()} are notified on change. */
  public void setEnabled(boolean value) {
    enabled.set(value);
  }

  @Override
  public void execute() {
    if (!enabled.get()) {
      throw new IllegalStateException("Command is disabled");
    }
    action.run();
  }

  @Override
  public ObservableValue<Boolean> canExecute() {
    return enabled;
  }
}
