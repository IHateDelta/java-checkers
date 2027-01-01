package lab.daniel_and_filip.java_checkers.client;

import java.util.ArrayList;

import lab.daniel_and_filip.java_checkers.frontend.ClientDataInterface;
import lab.daniel_and_filip.java_checkers.frontend.ClientFrontendInterface;
import lab.daniel_and_filip.java_checkers.lobby.GameResult;
import lab.daniel_and_filip.java_checkers.game.Game;
import lab.daniel_and_filip.java_checkers.lobby.Room;
import lab.daniel_and_filip.java_checkers.game.Board;

/**
 *
 * @author daniel
 */
public class ClientData implements ClientDataInterface {
    public int playerId;
    public Game game;
    public GameResult gameResult;
    public ArrayList<Room.RoomHeader> rooms;
    public Room.RoomHeader currentRoom;

    private boolean inRoom;
    private boolean gameStarted;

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

    public void gameCreated(Room.RoomHeader room){
        currentRoom = room;
        inRoom = true;
        gameStarted = false;
        frontend.onRoomCreated(room);
    }

    public void gameJoined(Room.RoomHeader room){
        currentRoom = room;
        inRoom = true;
        gameStarted = false;
        frontend.onRoomJoined(room);
    }

    public void playerJoined(Room.RoomHeader room){
        currentRoom = room;
        frontend.onPlayerJoined(room);
    }

    public void playerLeft(Room.RoomHeader room){
        currentRoom = room;
        frontend.onPlayerLeft(room);
    }

    public void gameStarted(Game game){
        this.game = game;
        inRoom = true;
        gameStarted = true;
        frontend.onGameStarted(game);
    }

    public void updateGame(Game game){
        this.game = game;
        frontend.onGameUpdated(game);
    }

    public void gameFinished(GameResult gameResult){
        this.gameResult = gameResult;
        currentRoom = null;
        inRoom = false;
        gameStarted = false;
        frontend.onGameFinished(gameResult);
    }

    public void nameSet(Boolean accepted){
        frontend.onNameSet(accepted);
    }

    public void gameLeft(Boolean accepted){
        if(accepted){
            currentRoom = null;
            inRoom = false;
            gameStarted = false;
        }
        frontend.onGameLeft(accepted);
    }

    public void startGame(Boolean accepted){
        frontend.onStartGame(accepted);
    }

    public void moveSent(Boolean accepted){
        frontend.onMoveSent(accepted);
    }

    @Override
    public boolean IsInRoom(){
        return inRoom;
    }

    @Override
    public boolean IsGameStarted(){
        return gameStarted;
    }

    @Override
    public Board getBoard(){
        if(game != null){
            return game.getBoard();
        }
        return null;
    }

    @Override
    public boolean isMyTurn(){
        if(game != null){
            return game.getCurrentPlayerId() == playerId;
        }
        return false;
    }

    @Override
    public int getMyId(){
        return playerId;
    }
    
    @Override
    public int[] getWhiteBlack(){
        return game.getPlayerIds();
    }
}
