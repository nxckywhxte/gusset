package io.gusset.mvvm;

import io.gusset.core.ObservableValue;

/**
 * A user-intent action with an observable readiness flag: views disable controls when the command
 * cannot run.
 */
public interface Command {

  /**
   * Performs the action.
   *
   * @throws IllegalStateException if the command is currently not executable
   */
  void execute();

  /**
   * Observes whether the command can currently execute.
   *
   * @return an observable holding true when {@link #execute()} may be called
   */
  ObservableValue<Boolean> canExecute();
}
