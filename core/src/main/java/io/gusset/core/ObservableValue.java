package io.gusset.core;

/** A value that can be read and observed for changes. */
public interface ObservableValue<T> {

  /** Returns the current value. Never null for null-marked packages. */
  T get();

  void addListener(ChangeListener<? super T> listener);

  void removeListener(ChangeListener<? super T> listener);
}
