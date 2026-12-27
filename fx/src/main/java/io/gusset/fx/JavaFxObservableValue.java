package io.gusset.fx;

import io.gusset.core.ObservableValue;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Bridges a gusset {@link ObservableValue} to the JavaFX world: the wrapper is a full JavaFX
 * observable consumable by any JavaFX-aware code.
 */
public final class JavaFxObservableValue<T> implements javafx.beans.value.ObservableValue<T> {

  private final ObservableValue<T> source;
  private final List<javafx.beans.InvalidationListener> invalidationListeners =
      new CopyOnWriteArrayList<>();
  private final List<javafx.beans.value.ChangeListener<? super T>> changeListeners =
      new CopyOnWriteArrayList<>();

  public JavaFxObservableValue(ObservableValue<T> source) {
    this.source = Objects.requireNonNull(source, "source");
    this.source.addListener((observable, oldValue, newValue) -> {
      for (javafx.beans.InvalidationListener listener : invalidationListeners) {
        listener.invalidated(this);
      }
      for (javafx.beans.value.ChangeListener<? super T> listener : changeListeners) {
        listener.changed(this, oldValue, newValue);
      }
    });
  }

  public static <T> JavaFxObservableValue<T> of(ObservableValue<T> source) {
    return new JavaFxObservableValue<>(source);
  }

  @Override
  public T getValue() {
    return source.get();
  }

  @Override
  public void addListener(javafx.beans.InvalidationListener listener) {
    invalidationListeners.add(Objects.requireNonNull(listener, "listener"));
  }

  @Override
  public void removeListener(javafx.beans.InvalidationListener listener) {
    invalidationListeners.remove(listener);
  }

  @Override
  public void addListener(javafx.beans.value.ChangeListener<? super T> listener) {
    changeListeners.add(Objects.requireNonNull(listener, "listener"));
  }

  @Override
  public void removeListener(javafx.beans.value.ChangeListener<? super T> listener) {
    changeListeners.remove(listener);
  }
}
