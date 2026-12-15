package lab.daniel_and_filip.java_checkers.server;

import java.io.Serializable;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import lab.daniel_and_filip.java_checkers.communication.Message;
import lab.daniel_and_filip.java_checkers.communication.MessageType;
import lab.daniel_and_filip.java_checkers.exceptions.LobbyException;
import lab.daniel_and_filip.java_checkers.lobby.GameResult;
import lab.daniel_and_filip.java_checkers.lobby.Lobby;
import  lab.daniel_and_filip.java_checkers.game.Game;
import  lab.daniel_and_filip.java_checkers.game.Move;
import lab.daniel_and_filip.java_checkers.lobby.Player;
import lab.daniel_and_filip.java_checkers.lobby.Room;
import lab.daniel_and_filip.java_checkers.state.State;

public class ServerData {
    public record MoveResult(boolean accepted, boolean finished){}

    private final Lobby lobby = new Lobby();
    private final Map<Integer, ServerClientData> clients = new ConcurrentHashMap<>();

    Lobby getLobby(){
        return lobby;
    }

    public synchronized State handleMessage(ServerClientData client, Message message){
        return client.handle(message);
    }

    public synchronized boolean connect(ServerClientData client, String name){
        try{
            Player.PlayerHeader player = lobby.addPlayer(name);
            client.setPlayerId(player.id());
            clients.put(player.id(), client);
            return true;
        }catch(LobbyException e){
            return false;
        }
    }

    public synchronized Room.RoomHeader createRoom(ServerClientData client){
        try{
            Room.RoomHeader room = lobby.createRoom(client.getPlayerId());
            client.setRoomId(room.id());
            client.setState(new ServerWaitingInGameState(this, client));
            send(client, MessageType.I_CREATE_GAME, room.id());
            updateLobby();
            return room;
        }catch(LobbyException e){
            return null;
        }
    }

    public synchronized boolean joinRoom(ServerClientData client, int roomId){
        List<ServerClientData> previousPlayers = clientsInRoom(roomId);
        try{
            lobby.joinRoom(client.getPlayerId(), roomId);
            client.setRoomId(roomId);
            client.setState(new ServerWaitingInGameState(this, client));
            send(client, MessageType.I_JOIN_GAME, roomId);
            Player.PlayerHeader joinedPlayer = lobby.getPlayerHeader(client.getPlayerId());
            for(ServerClientData previousPlayer : previousPlayers){
                send(previousPlayer, MessageType.I_PLAYER_JOINED, joinedPlayer);
            }
            updateLobby();
            return true;
        }catch(LobbyException e){
            updateLobby();
            return false;
        }
    }

    public synchronized boolean startGame(ServerClientData client){
        int roomId = client.getRoomId();
        try{
            lobby.startGame(client.getPlayerId(), roomId);
            Game game = lobby.getRoomGame(roomId);
            for(ServerClientData roomClient : clientsInRoom(roomId)){
                roomClient.setState(new ServerGameState(this, roomClient));
                send(roomClient, MessageType.I_GAME_STARTED, game);
            }
            return true;
        }catch(LobbyException e){
            return false;
        }
    }

    public synchronized boolean leaveRoom(ServerClientData client){
        int roomId = client.getRoomId();
        if(roomId < 0){
            return false;
        }

        List<ServerClientData> roomClients = clientsInRoom(roomId);
        Player.PlayerHeader leavingPlayer;
        boolean started;
        try{
            leavingPlayer = lobby.getPlayerHeader(client.getPlayerId());
            started = lobby.isRoomStarted(roomId);
            if(started){
                lobby.closeRoom(roomId);
                for(ServerClientData roomClient : roomClients){
                    roomClient.setRoomId(-1);
                    roomClient.setState(new ServerLobbyState(this, roomClient));
                }
            }else{
                lobby.leaveRoom(client.getPlayerId(), roomId);
                client.setRoomId(-1);
                client.setState(new ServerLobbyState(this, client));
            }
        }catch(LobbyException e){
            return false;
        }

        for(ServerClientData roomClient : roomClients){
            if(roomClient != client){
                send(roomClient, MessageType.I_PLAYER_LEFT, leavingPlayer);
            }
        }
        updateLobby();
        return true;
    }

    public synchronized MoveResult makeMove(ServerClientData client, Move move){
        int roomId = client.getRoomId();
        List<ServerClientData> roomClients = clientsInRoom(roomId);
        try{
            GameResult result = lobby.turnGame(client.getPlayerId(), roomId, move);
            if(result == null){
                Game game = lobby.getRoomGame(roomId);
                for(ServerClientData roomClient : roomClients){
                    send(roomClient, MessageType.I_UPDATE_GAME, game);
                }
                return new MoveResult(true, false);
            }

            for(ServerClientData roomClient : roomClients){
                roomClient.setRoomId(-1);
                roomClient.setState(new ServerLobbyState(this, roomClient));
                send(roomClient, MessageType.I_GAME_FINISHED, result);
            }
            updateLobby();
            return new MoveResult(true, true);
        }catch(LobbyException e){
            return new MoveResult(false, false);
        }
    }

    public synchronized void disconnect(ServerClientData client){
        int playerId = client.getPlayerId();
        if(playerId < 0){
            return;
        }
        if(client.getRoomId() >= 0){
            leaveRoom(client);
        }
        clients.remove(playerId, client);
        lobby.removePlayer(playerId);
        client.setRoomId(-1);
        client.setState(null);
        updateLobby();
    }

    public synchronized void updateLobby(){
        ArrayList<Room.RoomHeader> rooms = new ArrayList<>(lobby.getHeader().roomHeaders());
        for(ServerClientData client : clients.values()){
            send(client, MessageType.I_UPDATE_LOBBY, rooms);
        }
    }

    private List<ServerClientData> clientsInRoom(int roomId){
        ArrayList<ServerClientData> roomClients = new ArrayList<>();
        for(ServerClientData client : clients.values()){
            if(client.getRoomId() == roomId){
                roomClients.add(client);
            }
        }
        return roomClients;
    }

    private void send(ServerClientData client, MessageType messageType, Serializable data){
        try{
            client.send(messageType, data);
        }catch(UncheckedIOException e){
            System.err.println("Could not send message to player " + client.getPlayerId() + ": " + e.getMessage());
        }
    }
}
