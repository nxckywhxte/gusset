package io.gusset.core;

/** An {@link ObservableValue} that can be written to. */
public interface Property<T> extends ObservableValue<T> {

  void set(T newValue);
}
