package lab.daniel_and_filip.java_checkers.gui;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;

import lab.daniel_and_filip.java_checkers.lobby.Room;
import lab.daniel_and_filip.java_checkers.frontend.ClientActions;

public class LobbyPane extends BorderPane {
    private ClientActions actions;


    private final Label titleLabel = new Label("Lobby");
    private final ListView<Room.RoomHeader> roomList = new ListView<>();
    private final HBox buttonBox = new HBox(10);
    private final Button joinButton = new Button("Join");
    private final Button createButton = new Button("Create Room");

    public LobbyPane() {
        super();
        setPadding(new Insets(10));
        setStyle("-fx-background-color: #0074e9; -fx-font-size: 30px;");

        setAlignment(titleLabel, Pos.CENTER);

        joinButton.setStyle("-fx-background-color: white;");
        createButton.setStyle("-fx-background-color: white;");
        roomList.setStyle("-fx-background-color: #64ffff; -fx-font-size: 16px;");

        buttonBox.getChildren().addAll(joinButton, createButton);
        buttonBox.setAlignment(Pos.CENTER);

        this.setTop(titleLabel);
        this.setCenter(roomList);
        this.setBottom(buttonBox);
    }

    public void setActions(ClientActions _actions) {
        actions = _actions;
    }

    

   
}