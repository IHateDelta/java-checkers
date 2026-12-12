package lab.daniel_and_filip.java_checkers.lobby;

import lab.daniel_and_filip.java_checkers.exceptions.RoomException;

/**
 *
 * @author daniel
 */
public class Room {
    
    private Player[] players;
    private boolean started;
    private MockGame game;
    
    public Room(Player host) throws RoomException{
        if(host.isInGame()){
            throw new RoomException();
        }
        game = new MockGame();
        started = false;
        players = new Player[2];
        players[0] = host;
        players[1] = null;
    }
    
    public boolean getStarted(){
        return started;
    }
    
    public void join(Player player)throws RoomException{
        if(player.isInGame() || players[1] != null){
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
