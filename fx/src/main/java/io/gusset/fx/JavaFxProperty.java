package io.gusset.fx;

import io.gusset.core.Property;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import org.jspecify.annotations.Nullable;

/**
 * Bridges a gusset {@link Property} to the JavaFX world: a writable, observable JavaFX property
 * backed by gusset state. One-way binding from JavaFX sources is supported; bidirectional binding
 * is intentionally deferred.
 */
public final class JavaFxProperty<T> implements javafx.beans.property.Property<T> {

  private record Binding<T>(
      javafx.beans.value.ObservableValue<? extends T> observed,
      javafx.beans.value.ChangeListener<? super T> listener) {}

  private @Nullable Binding<T> binding;

  private final Property<T> source;
  private final @Nullable Object bean;
  private final String name;

  private final List<javafx.beans.InvalidationListener> invalidationListeners =
      new CopyOnWriteArrayList<>();
  private final List<javafx.beans.value.ChangeListener<? super T>> changeListeners =
      new CopyOnWriteArrayList<>();

  public JavaFxProperty(Property<T> source, @Nullable Object bean, String name) {
    this.source = Objects.requireNonNull(source, "source");
    this.bean = bean;
    this.name = Objects.requireNonNull(name, "name");
    this.source.addListener((observable, oldValue, newValue) -> {
      for (javafx.beans.InvalidationListener listener : invalidationListeners) {
        listener.invalidated(this);
      }
      for (javafx.beans.value.ChangeListener<? super T> listener : changeListeners) {
        listener.changed(this, oldValue, newValue);
      }
    });
  }

  public JavaFxProperty(Property<T> source, String name) {
    this(source, null, name);
  }

  public JavaFxProperty(Property<T> source) {
    this(source, null, "");
  }

  public static <T> JavaFxProperty<T> of(Property<T> source) {
    return new JavaFxProperty<>(source);
  }

  @Override
  public T getValue() {
    return source.get();
  }

  @Override
  public void setValue(T value) {
    source.set(value);
  }

  @Override
  public void bind(javafx.beans.value.ObservableValue<? extends T> newObservable) {
    Objects.requireNonNull(newObservable, "newObservable");
    unbind();
    javafx.beans.value.ChangeListener<? super T> listener =
        (observable, oldValue, newValue) -> source.set(newValue);
    newObservable.addListener(listener);
    source.set(newObservable.getValue());
    binding = new Binding<>(newObservable, listener);
  }

  @Override
  public void unbind() {
    if (binding != null) {
      binding.observed().removeListener(binding.listener());
      binding = null;
    }
  }

  @Override
  public boolean isBound() {
    return binding != null;
  }

  @Override
  public void bindBidirectional(javafx.beans.property.Property<T> other) {
    throw new UnsupportedOperationException("Bidirectional binding is not implemented yet");
  }

  @Override
  public void unbindBidirectional(javafx.beans.property.Property<T> other) {
    throw new UnsupportedOperationException("Bidirectional binding is not implemented yet");
  }

  @Override
  public @Nullable Object getBean() {
    return bean;
  }

  @Override
  public String getName() {
    return name;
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
