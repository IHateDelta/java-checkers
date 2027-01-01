package lab.daniel_and_filip.java_checkers.frontend;

import java.util.ArrayList;

import lab.daniel_and_filip.java_checkers.lobby.GameResult;
import lab.daniel_and_filip.java_checkers.game.Game;
import lab.daniel_and_filip.java_checkers.lobby.Room;

public interface ClientFrontendInterface {
    String getName();

    default void onClientReady(ClientActions actions){}

    default void onClientReady(ClientActions actions, ClientDataInterface clientData){
        onClientReady(actions);
    }

    default void onConnected(int playerId){}

    default void onLobbyUpdated(ArrayList<Room.RoomHeader> rooms){}

    default void onRoomCreated(Room.RoomHeader room){}

    default void onRoomJoined(Room.RoomHeader room){}

    default void onPlayerJoined(Room.RoomHeader room){}

    default void onPlayerLeft(Room.RoomHeader room){}

    default void onGameStarted(Game game){}

    default void onGameUpdated(Game game){}

    default void onGameFinished(GameResult gameResult){}

    default void onNameSet(boolean accepted){}

    default void onGameLeft(boolean accepted){}

    default void onStartGame(boolean accepted){}

    default void onMoveSent(boolean accepted){}
}
