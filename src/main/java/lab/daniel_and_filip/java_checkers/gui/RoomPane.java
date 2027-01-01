package lab.daniel_and_filip.java_checkers.gui;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import lab.daniel_and_filip.java_checkers.frontend.ClientActions;
import lab.daniel_and_filip.java_checkers.lobby.Room;

public class RoomPane extends VBox {
    private ClientActions actions;
    private final BooleanProperty disableStartButton = new SimpleBooleanProperty(true);

    private final Label titleLabel = new Label("Room");
    private final VBox roomInfo = new VBox(10);
    private final Label idLabel = new Label();
    private final Label hostLabel = new Label();
    private final Label guestLabel = new Label();
    private final HBox buttonBox = new HBox(10);
    private final Button startButton = new Button("Start Game");
    private final Button leaveButton = new Button("Leave Room");

    public RoomPane() {
        super(10);
        setPadding(new Insets(10));
        setStyle("-fx-background-color: #0074e9; -fx-font-size: 24px; -fx-text-fill: white;");
        setAlignment(Pos.CENTER);

        titleLabel.setStyle("-fx-font-size: 30px; -fx-text-fill: white; -fx-font-weight: bold;");

        roomInfo.setAlignment(Pos.CENTER);
        roomInfo.setPadding(new Insets(10));
        roomInfo.setStyle("-fx-background-color: white; -fx-text-fill: #0074e9; -fx-font-size: 24px;");

        idLabel.setStyle("-fx-background-color: white; -fx-text-fill: #0074e9; -fx-font-size: 24px;");
        hostLabel.setStyle("-fx-background-color: white; -fx-text-fill: #0074e9; -fx-font-size: 24px;");
        guestLabel.setStyle("-fx-background-color: white; -fx-text-fill: #0074e9; -fx-font-size: 24px;");

        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(10));

        startButton.setStyle("-fx-background-color: white; -fx-text-fill: #0074e9;");
        leaveButton.setStyle("-fx-background-color: white; -fx-text-fill: #0074e9;");

        startButton.disableProperty().bind(
            disableStartButton
        );

        startButton.setOnAction(e -> {
            actions.startGame();
        });

        leaveButton.setOnAction(e -> {
            actions.leaveGame();
        });

        roomInfo.getChildren().addAll(idLabel, hostLabel, guestLabel);
        buttonBox.getChildren().addAll(startButton, leaveButton);
        getChildren().addAll(titleLabel, roomInfo, buttonBox);
    }

    public void setActions(ClientActions actions) {
        this.actions = actions;
    }

    public void updateRoom(Room.RoomHeader room, boolean isHost) {
        idLabel.setText("Room ID: " + room.id());
        hostLabel.setText("Host: " + room.playerHeaders().get(0).Name() + " (#" + room.playerHeaders().get(0).id() + ")");
        if (room.playerHeaders().size() > 1) {
            guestLabel.setText("Guest: " + room.playerHeaders().get(1).Name() + " (#" + room.playerHeaders().get(1).id() + ")");
        } else {
            guestLabel.setText("Waiting for another player to join...");
        }

        if(isHost && room.playerHeaders().size() > 1) {
            disableStartButton.set(false);
        } else {
            disableStartButton.set(true);
        }
    }

}