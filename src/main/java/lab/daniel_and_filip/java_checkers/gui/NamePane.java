package lab.daniel_and_filip.java_checkers.gui;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class NamePane extends VBox {
    private final Label promptLabel = new Label("Enter your name:");
    private final TextField nameField = new TextField();
    private final Button submitButton = new Button("Submit");

    private CompletableFuture<String> pendingNameFuture;

    public NamePane() {
        super(20);
        setAlignment(Pos.CENTER);
        setFillWidth(true);
        setPadding(new Insets(32));
        setStyle("-fx-background-color: #0074e9;  -fx-text-fill: white; -fx-font-size: 40px;");

        promptLabel.setStyle("-fx-text-fill: white; -fx-font-size: 40px; -fx-font-weight: bold;");

        nameField.setStyle("-fx-background-color: white;  -fx-text-fill: #0074e9;");

        submitButton.setStyle("-fx-background-color: white;  -fx-text-fill: #0074e9;");

        submitButton.setOnAction(e -> completeName());
        nameField.setOnAction(e -> completeName());

        this.getChildren().addAll(promptLabel, nameField, submitButton);
    }

    private void completeName() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            return;
        }
        submitButton.setDisable(true);
        nameField.setDisable(true);

        if (pendingNameFuture != null && !pendingNameFuture.isDone()) {
            pendingNameFuture.complete(name);
        }
    }

    public String waitForName() {
        CompletableFuture<String> future = new CompletableFuture<>();
        Platform.runLater(() -> {
            if (pendingNameFuture != null && !pendingNameFuture.isDone()) {
                pendingNameFuture.cancel(false);
            }
            submitButton.setDisable(false);
            nameField.setDisable(false);
            nameField.clear();
            nameField.requestFocus();
            pendingNameFuture = future;
        });

        try {
            return future.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Exited", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Error", e.getCause());
        }
    }
}