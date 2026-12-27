package io.gusset.core;

/** Receives notifications when an {@link ObservableValue} changes its value. */
@FunctionalInterface
public interface ChangeListener<T> {

  void changed(ObservableValue<? extends T> observable, T oldValue, T newValue);
}
