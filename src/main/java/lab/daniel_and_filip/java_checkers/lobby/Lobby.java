package lab.daniel_and_filip.java_checkers.lobby;

import java.util.ArrayList;
import java.util.List;
import java.io.Serializable;

import lab.daniel_and_filip.java_checkers.exceptions.LobbyException;

/**
 *
 * @author daniel
 */
public class Lobby {
    public record LobbyHeader(List<Player.PlayerHeader> playerHeaders, List<Room.RoomHeader> roomHeaders) implements Serializable{}
    
    private List<Player> players;
    private List<Room> rooms;
    
    public Lobby(){
        players = new ArrayList<>();
        rooms = new ArrayList<>();
    }
    
    public LobbyHeader getHeader(){
        ArrayList<Player.PlayerHeader> playerHeaders = new ArrayList<>();
        ArrayList<Room.RoomHeader> roomHeaders = new ArrayList<>();
        
        for(Player player : players){
            playerHeaders.add(player.getHeader());
        }
        
        for(Room room : rooms){
            roomHeaders.add(room.getHeader());
        }
        
        return new LobbyHeader(playerHeaders, roomHeaders);
    }
    
    public List<Room.RoomHeader> avaibleRooms(){
        ArrayList<Room.RoomHeader> roomHeaders = new ArrayList<>();
        
        for(Room room : rooms){
            if(room.canJoin()){
                roomHeaders.add(room.getHeader());
            }
        }
        return roomHeaders;
    }
    
    private Player getPlayerById(int id) throws LobbyException{
        Player foundPlayer = null;
        for(Player player : players){
            if(player.getHeader().id() == id){
                foundPlayer = player;
                break;
            }
        }
        if(foundPlayer == null){
            throw new LobbyException();
        }
        return foundPlayer;
    }
    
    private Room getRoomById(int id) throws LobbyException{
        Room foundRoom = null;
        for(Room room : rooms){
            if(room.getHeader().id() == id){
                foundRoom = room;
                break;
            }
        }
        if(foundRoom == null){
            throw new LobbyException();
        }
        return foundRoom;
    }
    
    public void addPlayer(String name) throws LobbyException{
        for(Player player : players){
            if(player.getHeader().Name().equals(name)){ 
                throw new LobbyException();
            }
        }
        players.add(new Player(name));
    }
    
    public void createRoom(int creatorId) throws LobbyException{
        Player creator = getPlayerById(creatorId);
        Room room = new Room(creator);
        rooms.add(room);
    }
    
    public void joinRoom(int joinerId, int roomId) throws LobbyException{
        Player joiner = getPlayerById(joinerId);
        Room room = getRoomById(roomId);
        room.join(joiner);
    }
    
    public void leaveRoom(int leaverId, int roomId) throws LobbyException{
        Player leaver = getPlayerById(leaverId);
        Room room = getRoomById(roomId);
        if(room.leave(leaver)){
            rooms.remove(room);
        }
    }
    
    public void startGame(int hostId, int roomId) throws LobbyException{
        Player host = getPlayerById(hostId);
        Room room = getRoomById(roomId);
        room.start(host);
    }
    
    public GameResult turnGame(int playerId, int roomId, MockMove move)throws LobbyException{
        Player player = getPlayerById(playerId);
        Room room = getRoomById(roomId);
        GameResult result = room.turn(player,move);
        if(result!=null){
            rooms.remove(room);
        }
        return result;
    }
    
}
