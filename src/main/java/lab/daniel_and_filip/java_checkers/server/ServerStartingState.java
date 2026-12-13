package lab.daniel_and_filip.java_checkers.server;

import lab.daniel_and_filip.java_checkers.communication.MessageType;
import lab.daniel_and_filip.java_checkers.state.State;

public class ServerStartingState extends State {
    public ServerStartingState(ServerData serverData, ServerClientData client){
        socketHandlers.put(MessageType.SET_NAME, new ServerSocketHandler<String>(MessageType.SET_NAME, name -> {
            boolean accepted = serverData.connect(client, name);
            client.send(MessageType.V_SET_NAME, accepted);
            if(!accepted){
                return this;
            }
            client.send(MessageType.I_CONNECT, client.getPlayerId());
            serverData.updateLobby();
            return new ServerLobbyState(serverData, client);
        }));
    }
}
