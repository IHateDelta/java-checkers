package lab.daniel_and_filip.java_checkers.server;

import java.io.Serializable;

import lab.daniel_and_filip.java_checkers.communication.MessageType;
import lab.daniel_and_filip.java_checkers.state.State;

public class ServerLobbyState extends State {
    public ServerLobbyState(ServerData serverData, ServerClientData client){
        socketHandlers.put(MessageType.CREATE_GAME,
            new ServerSocketHandler<Serializable>(MessageType.CREATE_GAME, ignored -> {
                if(serverData.createRoom(client) == null){
                    return this;
                }
                return new ServerWaitingInGameState(serverData, client);
            }));
        socketHandlers.put(MessageType.JOIN_GAME,
            new ServerSocketHandler<Integer>(MessageType.JOIN_GAME, roomId -> {
                if(!serverData.joinRoom(client, roomId)){
                    return this;
                }
                return new ServerWaitingInGameState(serverData, client);
            }));
    }
}
