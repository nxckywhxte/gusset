package io.gusset.demo;

import io.gusset.core.Property;
import io.gusset.core.SimpleProperty;
import io.gusset.fx.JavaFxObservableValue;
import io.gusset.fx.JavaFxProperty;
import io.gusset.mvc.MvcController;
import io.gusset.mvvm.SimpleCommand;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public final class GussetApp extends Application {

  @Override
  public void start(Stage stage) {
    // model — gusset core state
    Property<String> input = new SimpleProperty<>("");
    Property<Integer> count = new SimpleProperty<>(0);

    // view model — mvvm command
    SimpleCommand addCommand = SimpleCommand.of(() -> count.set(count.get() + 1));

    // derived state: empty input disables the command
    Property<Boolean> disabled = new SimpleProperty<>(true);
    input.addListener((observable, oldValue, newValue) -> {
      boolean empty = newValue.isBlank();
      addCommand.setEnabled(!empty);
      disabled.set(empty);
    });

    // view — plain JavaFX controls
    TextField field = new TextField();
    field.setPromptText("Type something to enable the button");
    Button addButton = new Button("Add");
    Label countLabel = new Label();

    // bridges — fx
    JavaFxProperty<String> bridgedInput = JavaFxProperty.of(input);
    bridgedInput.bind(field.textProperty()); // one-way: UI -> gusset
    addButton.disableProperty().bind(JavaFxObservableValue.of(disabled));

    // controller — mvc renders model state into the label
    MvcController<Integer> counterController =
        new MvcController<>(count, value -> countLabel.setText("Count: " + value));

    addButton.setOnAction(event -> addCommand.execute());

    VBox root = new VBox(12, field, addButton, countLabel);
    root.setPadding(new Insets(16));
    root.setAlignment(Pos.TOP_CENTER);

    stage.setTitle("Gusset Demo");
    stage.setScene(new Scene(root, 320, 160));
    stage.show();

    counterController.attach(); // renders "Count: 0" right away
  }

  public static void main(String[] args) {
    launch(GussetApp.class, args);
  }
}
