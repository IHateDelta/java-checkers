package lab.daniel_and_filip.java_checkers.server;

import java.io.Serializable;

import lab.daniel_and_filip.java_checkers.communication.MessageType;
import lab.daniel_and_filip.java_checkers.state.State;

public class ServerWaitingInGameState extends State {
    public ServerWaitingInGameState(ServerData serverData, ServerClientData client){
        socketHandlers.put(MessageType.START_GAME,
            new ServerSocketHandler<Serializable>(MessageType.START_GAME, ignored -> {
                boolean accepted = serverData.startGame(client);
                client.send(MessageType.V_START_GAME, accepted);
                if(accepted){
                    return new ServerGameState(serverData, client);
                }
                return this;
            }));
        socketHandlers.put(MessageType.LEAVE_GAME,
            new ServerSocketHandler<Serializable>(MessageType.LEAVE_GAME, ignored -> {
                boolean accepted = serverData.leaveRoom(client);
                client.send(MessageType.V_LEAVE_GAME, accepted);
                if(accepted){
                    return new ServerLobbyState(serverData, client);
                }
                return this;
            }));
    }
}
