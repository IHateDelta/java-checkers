package lab.daniel_and_filip.java_checkers.lobby;

import java.util.ArrayList;
import java.util.List;

import lab.daniel_and_filip.java_checkers.exceptions.RoomException;

/**
 *
 * @author daniel
 */
public class Room {
    public record RoomHeader(int id, List<Player.PlayerHeader> playerHeaders, boolean started){}
    
    private static int nextId = 0;
    
    private int id;
    private Player[] players;
    private boolean started;
    private MockGame game;
    
    public Room(Player host) throws RoomException{
        synchronized(this){
            if (host == null || host.isInGame()) {
                throw new RoomException();
            }
            id = nextId;
            nextId++;
            game = new MockGame();
            started = false;
            players = new Player[2];
            players[0] = host;
            players[1] = null;
            host.setInGame(true);
        }
    }
    
    public RoomHeader getHeader(){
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

    public synchronized void join(Player player)throws RoomException{
        if(player == null || player.isInGame() || players[1] != null){
            throw new RoomException();
        }
        player.setInGame(true);
        players[1]=player;
    }
    
    public boolean leave(Player player)throws RoomException{
        if(player == players[0]){
            if(players[1] != null){
                player.setInGame(false);
                players[0] = null;
                return true;
            }else{
                players[0]=players[1];
                players[1]=null;
                return false;
            }
        }else if(player == players[1]){
            players[1]=null;
            return false;
        }else{
            throw new RoomException();
        }
    }
    
    public void start() throws RoomException{
        if(started || players[1] == null){
            throw new RoomException();
        }
        started = true;
    }
    
    public boolean turn(Player player, MockMove move) throws Exception{
        int id;
        if(player == players[0]){
            id = 0;
        }else if(player==players[1]){
            id = 1;
        }else{
            throw new RoomException();
        }
        return game.turn(id, move);
    }
    
    
}
