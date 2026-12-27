package io.gusset.fx;

import io.gusset.core.ChangeListener;
import io.gusset.core.ObservableValue;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Bridges a JavaFX {@link javafx.beans.value.ObservableValue} into the gusset world. The JavaFX
 * source is unannotated; a null from it is treated as a contract violation and rejected eagerly.
 */
public final class GussetObservableValue<T> implements ObservableValue<T> {

  private final javafx.beans.value.ObservableValue<T> source;
  private final List<ChangeListener<? super T>> listeners = new CopyOnWriteArrayList<>();

  public GussetObservableValue(javafx.beans.value.ObservableValue<T> source) {
    this.source = Objects.requireNonNull(source, "source");
    this.source.addListener((observable, oldValue, newValue) -> {
      T from = Objects.requireNonNull(oldValue, "oldValue");
      T to = Objects.requireNonNull(newValue, "newValue");
      for (ChangeListener<? super T> listener : listeners) {
        listener.changed(this, from, to);
      }
    });
  }

  public static <T> GussetObservableValue<T> of(javafx.beans.value.ObservableValue<T> source) {
    return new GussetObservableValue<>(source);
  }

  @Override
  public T get() {
    return Objects.requireNonNull(source.getValue(), "source produced null");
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
