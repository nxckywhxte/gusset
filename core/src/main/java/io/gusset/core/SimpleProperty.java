package io.gusset.core;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Thread-safe {@link Property} implementation. Listeners are notified outside of locks and may add
 * or remove listeners during notification.
 */
public final class SimpleProperty<T> implements Property<T> {

  private final List<ChangeListener<? super T>> listeners = new CopyOnWriteArrayList<>();

  private T value;

  public SimpleProperty(T initialValue) {
    this.value = Objects.requireNonNull(initialValue, "initialValue");
  }

  @Override
  public T get() {
    return value;
  }

  @Override
  public void set(T newValue) {
    T oldValue = value;
    if (Objects.equals(oldValue, newValue)) {
      return;
    }
    value = newValue;
    for (ChangeListener<? super T> listener : listeners) {
      listener.changed(this, oldValue, newValue);
    }
  }

  @Override
  public void addListener(ChangeListener<? super T> listener) {
    listeners.add(Objects.requireNonNull(listener, "listener"));
  }

  @Override
  public void removeListener(ChangeListener<? super T> listener) {
    listeners.remove(listener);
  }
}
