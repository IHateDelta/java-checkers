package lab.daniel_and_filip.java_checkers.client;

import java.util.ArrayList;

import lab.daniel_and_filip.java_checkers.frontend.ClientFrontendInterface;
import lab.daniel_and_filip.java_checkers.lobby.GameResult;
import lab.daniel_and_filip.java_checkers.mockgame.MockGame;
import lab.daniel_and_filip.java_checkers.lobby.Player;
import lab.daniel_and_filip.java_checkers.lobby.Room;

/**
 *
 * @author daniel
 */
public class ClientData {
    public int playerId;
    public int gameId;
    public MockGame game;
    public GameResult gameResult;
    public ArrayList<Room.RoomHeader> rooms;

    private final ClientFrontendInterface frontend;

    public ClientData(ClientFrontendInterface frontend){
        this.frontend = frontend;
    }

    public void connected(Integer playerId){
        this.playerId = playerId;
        frontend.onConnected(playerId);
    }

    public void updateLobby(ArrayList<Room.RoomHeader> rooms){
        this.rooms = rooms;
        frontend.onLobbyUpdated(rooms);
    }

    public void gameCreated(Integer gameId){
        this.gameId = gameId;
        frontend.onGameCreated(gameId);
    }

    public void gameJoined(Integer gameId){
        this.gameId = gameId;
        frontend.onGameJoined(gameId);
    }

    public void playerJoined(Player.PlayerHeader player){
        frontend.onPlayerJoined(player);
    }

    public void playerLeft(Player.PlayerHeader player){
        frontend.onPlayerLeft(player);
    }

    public void gameStarted(MockGame game){
        this.game = game;
        frontend.onGameStarted(game);
    }

    public void updateGame(MockGame game){
        this.game = game;
        frontend.onGameUpdated(game);
    }

    public void gameFinished(GameResult gameResult){
        this.gameResult = gameResult;
        frontend.onGameFinished(gameResult);
    }

    public void nameSet(Boolean accepted){
        frontend.onNameSet(accepted);
    }

    public void gameLeft(Boolean accepted){
        frontend.onGameLeft(accepted);
    }

    public void startGame(Boolean accepted){
        frontend.onStartGame(accepted);
    }

    public void moveSent(Boolean accepted){
        frontend.onMoveSent(accepted);
    }
}
