package lab.daniel_and_filip.java_checkers.lobby;

import lab.daniel_and_filip.java_checkers.mockgame.MockGame;
import lab.daniel_and_filip.java_checkers.mockgame.MockMove;
import java.util.ArrayList;
import java.util.List;
import java.io.Serializable;

import lab.daniel_and_filip.java_checkers.exceptions.LobbyException;
import lab.daniel_and_filip.java_checkers.Board.Move;
import lab.daniel_and_filip.java_checkers.Board.Game;

/**
 *
 * @author daniel
 */
public class Lobby {
    public record LobbyHeader(List<Player.PlayerHeader> playerHeaders, List<Room.RoomHeader> roomHeaders) implements Serializable{}
    
    private final List<Player> players;
    private final List<Room> rooms;
    
    public Lobby(){
        players = new ArrayList<>();
        rooms = new ArrayList<>();
    }
    
    public synchronized LobbyHeader getHeader(){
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
    
    public synchronized List<Room.RoomHeader> avaibleRooms(){
        ArrayList<Room.RoomHeader> roomHeaders = new ArrayList<>();
        
        for(Room room : rooms){
            if(room.canJoin()){
                roomHeaders.add(room.getHeader());
            }
        }
        return roomHeaders;
    }

    public synchronized List<Room.RoomHeader> availableRooms(){
        return avaibleRooms();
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
    
    public synchronized Player.PlayerHeader addPlayer(String name) throws LobbyException{
        for(Player player : players){
            if(player.getHeader().Name().equals(name)){ 
                throw new LobbyException();
            }
        }
        Player player = new Player(name);
        players.add(player);
        return player.getHeader();
    }
    
    public synchronized void removePlayer(int playerId){
        players.removeIf(player -> player.getHeader().id() == playerId);
    }

    public synchronized Player.PlayerHeader getPlayerHeader(int playerId) throws LobbyException{
        return getPlayerById(playerId).getHeader();
    }

    public synchronized Room.RoomHeader createRoom(int creatorId) throws LobbyException{
        Player creator = getPlayerById(creatorId);
        Room room = new Room(creator);
        rooms.add(room);
        return room.getHeader();
    }
    
    public synchronized Room.RoomHeader joinRoom(int joinerId, int roomId) throws LobbyException{
        Player joiner = getPlayerById(joinerId);
        Room room = getRoomById(roomId);
        room.join(joiner);
        return room.getHeader();
    }
    
    public synchronized boolean leaveRoom(int leaverId, int roomId) throws LobbyException{
        Player leaver = getPlayerById(leaverId);
        Room room = getRoomById(roomId);
        if(room.leave(leaver)){
            rooms.remove(room);
            return true;
        }
        return false;
    }
    
    public synchronized void startGame(int hostId, int roomId) throws LobbyException{
        Player host = getPlayerById(hostId);
        Room room = getRoomById(roomId);
        room.start(host);
    }
    
    public synchronized GameResult turnGame(int playerId, int roomId, Move move)throws LobbyException{
        Player player = getPlayerById(playerId);
        Room room = getRoomById(roomId);
        GameResult result = room.turn(player,move);
        if(result!=null){
            rooms.remove(room);
        }
        return result;
    }

    public synchronized List<Player.PlayerHeader> getRoomPlayers(int roomId) throws LobbyException{
        return getRoomById(roomId).getPlayers();
    }

    public synchronized Game getRoomGame(int roomId) throws LobbyException{
        return getRoomById(roomId).getGame();
    }

    public synchronized boolean isRoomStarted(int roomId) throws LobbyException{
        return getRoomById(roomId).isStarted();
    }

    public synchronized List<Player.PlayerHeader> closeRoom(int roomId) throws LobbyException{
        Room room = getRoomById(roomId);
        List<Player.PlayerHeader> players = room.getPlayers();
        room.close();
        rooms.remove(room);
        return players;
    }
    
}
