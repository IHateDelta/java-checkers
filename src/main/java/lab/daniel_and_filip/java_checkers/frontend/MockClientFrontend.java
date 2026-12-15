package lab.daniel_and_filip.java_checkers.frontend;

import java.util.ArrayList;

import lab.daniel_and_filip.java_checkers.lobby.GameResult;
import lab.daniel_and_filip.java_checkers.mockgame.MockGame;
import lab.daniel_and_filip.java_checkers.mockgame.MockMove;
import lab.daniel_and_filip.java_checkers.lobby.Player;
import lab.daniel_and_filip.java_checkers.lobby.Room;

public class MockClientFrontend implements ClientFrontendInterface {
    @Override
    public String getName(){
        return "Mock player";
    }

    @Override
    public MockMove getMove(){
        return new MockMove();
    }

    @Override
    public void onConnected(int playerId){
        System.out.println("Connected as player " + playerId);
    }

    @Override
    public void onLobbyUpdated(ArrayList<Room.RoomHeader> rooms){
        System.out.println("Lobby updated: " + rooms);
    }

    @Override
    public void onGameCreated(int gameId){
        System.out.println("Created game " + gameId);
    }

    @Override
    public void onGameJoined(int gameId){
        System.out.println("Joined game " + gameId);
    }

    @Override
    public void onPlayerJoined(Player.PlayerHeader player){
        System.out.println("Player joined: " + player);
    }

    @Override
    public void onPlayerLeft(Player.PlayerHeader player){
        System.out.println("Player left: " + player);
    }

    @Override
    public void onGameStarted(MockGame game){
        System.out.println("Game started");
    }

    @Override
    public void onGameUpdated(MockGame game){
        System.out.println("Game updated");
    }

    @Override
    public void onGameFinished(GameResult gameResult){
        System.out.println("Game finished: " + gameResult);
    }
}
