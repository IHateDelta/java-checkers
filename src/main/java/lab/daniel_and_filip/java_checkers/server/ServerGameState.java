package lab.daniel_and_filip.java_checkers.server;

import java.io.Serializable;

import lab.daniel_and_filip.java_checkers.communication.MessageType;
import lab.daniel_and_filip.java_checkers.mockgame.MockMove;
import lab.daniel_and_filip.java_checkers.state.State;

public class ServerGameState extends State {
    public ServerGameState(ServerData serverData, ServerClientData client){
        socketHandlers.put(MessageType.SEND_MOVE,
            new ServerSocketHandler<MockMove>(MessageType.SEND_MOVE, move -> {
                ServerData.MoveResult result = serverData.makeMove(client, move);
                client.send(MessageType.V_SEND_MOVE, result.accepted());
                if(result.finished()){
                    return new ServerLobbyState(serverData, client);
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
