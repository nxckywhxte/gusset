package io.gusset.mvc;

import io.gusset.core.ChangeListener;
import io.gusset.core.ObservableValue;
import java.util.Objects;

/**
 * Wires observable model state to a view: on attach renders the current state once, then re-renders
 * on every change; on detach stops listening.
 *
 * <p>Callbacks run on the thread that mutates the model. If the model is updated off the UI thread,
 * the view is responsible for marshalling the render call.
 *
 * @param <S> the type of model state
 */
public final class MvcController<S> {

  private final ObservableValue<S> state;
  private final MvcView<S> view;
  private final ChangeListener<S> forwarder;
  private boolean attached;

  public MvcController(ObservableValue<S> state, MvcView<S> view) {
    this.state = Objects.requireNonNull(state, "state");
    this.view = Objects.requireNonNull(view, "view");
    this.forwarder = (observable, oldValue, newValue) -> view.render(newValue);
  }

  /**
   * Subscribes the view to model state and renders the current value. Repeated calls are
   * idempotent: the listener is registered only once, but the view is re-rendered every time.
   */
  public void attach() {
    if (!attached) {
      attached = true;
      state.addListener(forwarder);
    }
    view.render(state.get());
  }

  /** Unsubscribes the view from model state. Repeated calls are no-ops. */
  public void detach() {
    if (attached) {
      attached = false;
      state.removeListener(forwarder);
    }
  }

  public boolean isAttached() {
    return attached;
  }
}
