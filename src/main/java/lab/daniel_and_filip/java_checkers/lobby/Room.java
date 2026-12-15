package lab.daniel_and_filip.java_checkers.lobby;

import lab.daniel_and_filip.java_checkers.mockgame.MockGame;
import lab.daniel_and_filip.java_checkers.mockgame.MockMove;
import java.util.ArrayList;
import java.util.List;
import java.io.Serializable;
import java.util.concurrent.atomic.AtomicInteger;

import lab.daniel_and_filip.java_checkers.exceptions.GameOverException;
import lab.daniel_and_filip.java_checkers.exceptions.RoomException;
import lab.daniel_and_filip.java_checkers.Board.Game;
import lab.daniel_and_filip.java_checkers.Board.Move;
import org.javatuples.Pair;

/**
 *
 * @author daniel
 */
public class Room {
    public record RoomHeader(int id, List<Player.PlayerHeader> playerHeaders, boolean started) implements Serializable{}
    
    private static final AtomicInteger NEXT_ID = new AtomicInteger();
    
    private final int id = NEXT_ID.getAndIncrement();
    private final Player[] players;
    private boolean started;
    private Game game;
    
    public Room(Player host) throws RoomException{
        if (host == null || host.isInGame()) {
            throw new RoomException();
        }
        game = new Game();
        started = false;
        players = new Player[2];
        players[0] = host;
        host.setInGame(true);
    }
    
     synchronized RoomHeader getHeader(){
        ArrayList<Player.PlayerHeader> playerHeaders = new ArrayList<>();
        for(Player player: players){
            if(player!=null){
                playerHeaders.add(player.getHeader());
            }
        }
        return new RoomHeader(id,playerHeaders,started);
    }
    
    public synchronized boolean getStarted(){
        return started;
    }
    
    public synchronized boolean canJoin(){
        return !(started || players[1] != null);
    }

    public synchronized List<Player.PlayerHeader> getPlayers(){
        ArrayList<Player.PlayerHeader> playerHeaders = new ArrayList<>();
        for(Player player : players){
            if(player != null){
                playerHeaders.add(player.getHeader());
            }
        }
        return playerHeaders;
    }

    public synchronized boolean hasPlayer(int playerId){
        for(Player player : players){
            if(player != null && player.getHeader().id() == playerId){
                return true;
            }
        }
        return false;
    }

    public synchronized void join(Player player)throws RoomException{
        if(player == null || player.isInGame() || players[1] != null){
            throw new RoomException();
        }
        player.setInGame(true);
        players[1]=player;
    }
    
    public synchronized boolean leave(Player player)throws RoomException{
        if(player == players[0]){
            player.setInGame(false);
            if(players[1] != null){
                players[0] = players[1];
                players[1] = null;
                return false;
            }
            players[0] = null;
            return true;
        }else if(player == players[1]){
            player.setInGame(false);
            players[1] = null;
            return players[0] == null;
        }else{
            throw new RoomException();
        }
    }
    
    public synchronized void start(Player player) throws RoomException{
        if(started || players[1] == null || player != players[0]){
            throw new RoomException();
        }
        started = true;
    }
    
    public synchronized GameResult turn(Player player, Move move) throws RoomException{
        int id;
        if(player == players[0]){
            id = 0;
        }else if(player==players[1]){
            id = 1;
        }else{
            throw new RoomException();
        }
        Boolean finished = false;
        try{
            game.makeAMove(id, move);
        } catch(GameOverException e){
            finished = true;
        }
        if(finished){
            int winner = game.getWinner();
            players[0].setInGame(false);
            players[1].setInGame(false); 
            return new GameResult(new ArrayList<Pair<Player.PlayerHeader,GameOutcome> >
                (List.of(
                    new Pair<>(players[winner].getHeader(), GameOutcome.WIN),
                    new Pair<>(players[1 - winner].getHeader(),GameOutcome.LOSE)
                ))
            );
        }else{
            return null;
        }
    }

    public synchronized Game getGame(){
        return game.copy();
    }

    public synchronized boolean isStarted(){
        return started;
    }

    public synchronized void close(){
        for(Player player : players){
            if(player != null){
                player.setInGame(false);
            }
        }
        players[0] = null;
        players[1] = null;
    }
    
    
}
