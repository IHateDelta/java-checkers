package lab.daniel_and_filip.java_checkers.gui;

import java.util.List;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

import lab.daniel_and_filip.java_checkers.frontend.ClientActions;
import lab.daniel_and_filip.java_checkers.lobby.Player;
import lab.daniel_and_filip.java_checkers.lobby.Room;

public class LobbyPane extends BorderPane {
    private ClientActions actions;

    private final Label titleLabel = new Label("Lobby");
    private final ListView<Room.RoomHeader> roomList = new ListView<>();
    private final Label replaceLabel = new Label("No rooms available. Create new room.");
    private final HBox buttonBox = new HBox(10);
    private final Button joinButton = new Button("Join");
    private final Button createButton = new Button("Create Room");

    public LobbyPane() {
        super();
        setPadding(new Insets(12));
        setStyle("-fx-background-color: #0074e9;");

        titleLabel.setStyle("-fx-font-size: 30px; -fx-text-fill: white; -fx-font-weight: bold;");
        BorderPane.setAlignment(titleLabel, Pos.CENTER);
        BorderPane.setMargin(titleLabel, new Insets(0, 0, 12, 0));

        roomList.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        replaceLabel.setStyle("-fx-text-fill: #0074e9; -fx-font-size: 30px; -fx-background-color: white;");
        roomList.setPlaceholder(replaceLabel);

        roomList.setCellFactory(lv -> new RoomCell());

        joinButton.setStyle("-fx-background-color: white; -fx-font-size: 16px; -fx-padding: 8 20;");
        createButton.setStyle("-fx-background-color: white; -fx-font-size: 16px; -fx-padding: 8 20;");

        joinButton.disableProperty().bind(
            roomList.getSelectionModel().selectedItemProperty().isNull()
        );

        joinButton.setOnAction(e -> {
            Room.RoomHeader selected = roomList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                actions.joinGame(selected.id());
            }
        });

        createButton.setOnAction(e -> {
            actions.createGame();
        });

        buttonBox.getChildren().addAll(createButton, joinButton);
        buttonBox.setAlignment(Pos.CENTER);
        BorderPane.setMargin(buttonBox, new Insets(12, 0, 0, 0));

        setTop(titleLabel);
        setCenter(roomList);
        setBottom(buttonBox);
    }

    public void setActions(ClientActions actions) {
        this.actions = actions;
    }

    public int getSelectedRoomId() {
        Room.RoomHeader selected = roomList.getSelectionModel().getSelectedItem();
        return selected != null ? selected.id() : -1;
    }

    public void updateRooms(List<Room.RoomHeader> rooms) {
        Room.RoomHeader previous = roomList.getSelectionModel().getSelectedItem();
        int previousId = previous != null ? previous.id() : -1;

        roomList.getItems().setAll(rooms);

        if (previousId != -1) {
            rooms.stream()
                .filter(r -> r.id() == previousId)
                .findFirst()
                .ifPresent(r -> roomList.getSelectionModel().select(r));
        }
    }

    private static final class RoomCell extends ListCell<Room.RoomHeader> {
        private final HBox row = new HBox(16);
        private final Label roomIdLabel = new Label();
        private final Label hostLabel = new Label();

        private RoomCell() {
            roomIdLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");
            hostLabel.setStyle("-fx-font-size: 15px;");
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(6, 10, 6, 10));
            row.getChildren().addAll(roomIdLabel, hostLabel);
        }

        @Override
        protected void updateItem(Room.RoomHeader item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setGraphic(null);
                setText(null);
                return;
            }

            List<Player.PlayerHeader> players = item.playerHeaders();
            String hostText;
            if (players == null || players.isEmpty()) {
                hostText = "Host: ?";
            } else {
                Player.PlayerHeader host = players.get(0);
                hostText = "Host: " + host.Name() + " (#" + host.id() + ")";
            }

            roomIdLabel.setText("Room #" + item.id());
            hostLabel.setText(hostText);

            setText(null);
            setGraphic(row);
        }
    }
}