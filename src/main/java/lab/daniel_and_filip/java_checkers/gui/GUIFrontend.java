package lab.daniel_and_filip.java_checkers.gui;

import java.util.ArrayList;
import org.javatuples.Pair;

import javafx.stage.Stage;
import javafx.application.Platform;
import javafx.scene.Scene;

import lab.daniel_and_filip.java_checkers.console.Clr;
import lab.daniel_and_filip.java_checkers.frontend.ClientActions;
import lab.daniel_and_filip.java_checkers.frontend.ClientDataInterface;
import lab.daniel_and_filip.java_checkers.frontend.ClientFrontendInterface;
import lab.daniel_and_filip.java_checkers.game.Board;
import lab.daniel_and_filip.java_checkers.game.Game;
import lab.daniel_and_filip.java_checkers.game.Move;
import lab.daniel_and_filip.java_checkers.game.Piece;
import lab.daniel_and_filip.java_checkers.lobby.GameOutcome;
import lab.daniel_and_filip.java_checkers.lobby.GameResult;
import lab.daniel_and_filip.java_checkers.lobby.Player;
import lab.daniel_and_filip.java_checkers.lobby.Room;

public class GUIFrontend implements ClientFrontendInterface {
    private volatile ClientActions actions;
    private volatile ClientDataInterface data;

    private final Stage stage;
    private Scene currentScene;
    private final NamePane namePane = new NamePane();
    private final LobbyPane lobbyPane = new LobbyPane();
    private final RoomPane roomPane = new RoomPane();
    
    public GUIFrontend(Stage _stage){
        actions = null;
        data = null;
        stage = _stage;
        Platform.runLater(() -> {
            stage.setTitle("Java Checkers");
            stage.setMinHeight(800);
            stage.setMinWidth(800);
            stage.show();

            currentScene = new Scene(namePane,800,800);
            stage.setScene(currentScene);
        });
    }

    @Override
    public String getName(){
        return namePane.waitForName();
    } 

    @Override
    public void onClientReady(ClientActions clientActions, ClientDataInterface clientData){
        actions = clientActions;
        data = clientData;
    }

    @Override
    public void onConnected(int playerId){
        Platform.runLater(() -> {
            currentScene = new Scene(lobbyPane,800,800);
            stage.setScene(currentScene);
            lobbyPane.setActions(actions);
        });
        
    }

    @Override
    public void onLobbyUpdated(ArrayList<Room.RoomHeader> rooms){
        ClientDataInterface clientData = data;
        if(clientData == null || clientData.IsInRoom()){
            return;
        }

        Platform.runLater(() -> lobbyPane.updateRooms(rooms));
    }

    @Override
    public void onRoomCreated(Room.RoomHeader room){
        Platform.runLater(() -> {
            currentScene = new Scene(roomPane,800,800);
            stage.setScene(currentScene);
            roomPane.setActions(actions);
            roomPane.updateRoom(room, true);
        });
    }

    @Override
    public void onRoomJoined(Room.RoomHeader room){
        Platform.runLater(() -> {
            currentScene = new Scene(roomPane,800,800);
            stage.setScene(currentScene);
            roomPane.setActions(actions);
            roomPane.updateRoom(room, false);
        });
    }

    @Override
    public void onPlayerJoined(Room.RoomHeader room){
        Platform.runLater(() -> roomPane.updateRoom(room, true));
    }

    @Override
    public void onPlayerLeft(Room.RoomHeader room){
        Platform.runLater(() -> roomPane.updateRoom(room, true));
    }

    @Override
    public void onGameStarted(Game game){
        
    }

    @Override
    public void onGameUpdated(Game game){
        
    }

    @Override
    public void onGameFinished(GameResult gameResult){
        
    }

    @Override
    public void onGameLeft(boolean accepted){
        Platform.runLater(() -> {
            currentScene = new Scene(lobbyPane,800,800);
            stage.setScene(currentScene);
            lobbyPane.setActions(actions);
        });
    }

    @Override
    public void onStartGame(boolean accepted){
        
    }

    @Override
    public void onMoveSent(boolean accepted){
        
    }

}