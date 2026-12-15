package lab.daniel_and_filip.java_checkers.frontend;

import java.util.ArrayList;

import lab.daniel_and_filip.java_checkers.lobby.GameResult;
import  lab.daniel_and_filip.java_checkers.game.Game;
import  lab.daniel_and_filip.java_checkers.game.Move;
import lab.daniel_and_filip.java_checkers.lobby.Player;
import lab.daniel_and_filip.java_checkers.lobby.Room;

/**
 * Frontend callbacks run synchronously on the thread executing the client socket loop.
 * UI implementations should dispatch callback work to their UI thread.
 */
public interface ClientFrontendInterface {
    String getName();

    Move getMove();

    default void onClientReady(ClientActions actions){}

    default void onConnected(int playerId){}

    default void onLobbyUpdated(ArrayList<Room.RoomHeader> rooms){}

    default void onGameCreated(int gameId){}

    default void onGameJoined(int gameId){}

    default void onPlayerJoined(Player.PlayerHeader player){}

    default void onPlayerLeft(Player.PlayerHeader player){}

    default void onGameStarted(Game game){}

    default void onGameUpdated(Game game){}

    default void onGameFinished(GameResult gameResult){}

    default void onNameSet(boolean accepted){}

    default void onGameLeft(boolean accepted){}

    default void onStartGame(boolean accepted){}

    default void onMoveSent(boolean accepted){}
}
