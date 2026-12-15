package lab.daniel_and_filip.java_checkers.lobby;

import lab.daniel_and_filip.java_checkers.exceptions.RoomException;
import org.javatuples.Pair;

import java.util.ArrayList;
import java.util.List;
import java.io.Serializable;
import java.util.concurrent.atomic.AtomicInteger;
import  lab.daniel_and_filip.java_checkers.game.Game;
import  lab.daniel_and_filip.java_checkers.game.Move;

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
        game = null;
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
        game = new Game(players[0].getHeader().id(), players[1].getHeader().id());
    }
    
    public synchronized GameResult turn(Player player, Move move) throws RoomException{
        boolean finished = game.makeAMove(player.getHeader().id(), move);
        if(finished){
            players[0].setInGame(false);
            players[1].setInGame(false);
            int winnerId = game.getWinner();
            int winnerIndex;
            if(winnerId == players[0].getHeader().id()){
                winnerIndex = 0;
            }else if(winnerId == players[1].getHeader().id()){
                winnerIndex = 1;
            }else{
                throw new RoomException();
            }
                
            return new GameResult(new ArrayList<Pair<Player.PlayerHeader,GameOutcome> >
                (List.of(
                    new Pair<>(players[winnerIndex].getHeader(), GameOutcome.WIN),
                    new Pair<>(players[1 - winnerIndex].getHeader(),GameOutcome.LOSE)
                ))
            );
        }else{
            return null;
        }
    }

    public synchronized Game getGame() throws RoomException{
        if(game == null){
            throw new RoomException();
        }
        return new Game(game);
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
