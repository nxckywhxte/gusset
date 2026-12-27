package io.gusset.mvc;

/**
 * A view renders model state. Implementations are typically small side-effecting lambdas or thin
 * adapters over an existing UI toolkit.
 *
 * @param <S> the type of rendered state
 */
@FunctionalInterface
public interface MvcView<S> {

  /**
   * Renders the given state. Called on the thread that mutates the model.
   *
   * @param state the state to render, never null
   */
  void render(S state);
}
