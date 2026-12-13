package lab.daniel_and_filip.java_checkers.client;

import lab.daniel_and_filip.java_checkers.communication.MessageType;
import lab.daniel_and_filip.java_checkers.lobby.GameResult;
import lab.daniel_and_filip.java_checkers.lobby.MockGame;
import lab.daniel_and_filip.java_checkers.lobby.Player;
import lab.daniel_and_filip.java_checkers.state.State;

public class ClientWaitingState extends State {
    public ClientWaitingState(ClientData clientData){
        socketHandlers.put(MessageType.I_CONNECT,
            new ClientInformHandler<Integer>(clientData, MessageType.I_CONNECT, clientData::connected));
        socketHandlers.put(MessageType.I_UPDATE_LOBBY, new ClientUpdateLobbyHandler(clientData));
        socketHandlers.put(MessageType.I_CREATE_GAME,
            new ClientInformHandler<Integer>(clientData, MessageType.I_CREATE_GAME, clientData::gameCreated));
        socketHandlers.put(MessageType.I_JOIN_GAME,
            new ClientInformHandler<Integer>(clientData, MessageType.I_JOIN_GAME, clientData::gameJoined));
        socketHandlers.put(MessageType.I_PLAYER_JOINED,
            new ClientInformHandler<Player.PlayerHeader>(clientData, MessageType.I_PLAYER_JOINED, clientData::playerJoined));
        socketHandlers.put(MessageType.I_PLAYER_LEFT,
            new ClientInformHandler<Player.PlayerHeader>(clientData, MessageType.I_PLAYER_LEFT, clientData::playerLeft));
        socketHandlers.put(MessageType.I_GAME_STARTED,
            new ClientInformHandler<MockGame>(clientData, MessageType.I_GAME_STARTED, clientData::gameStarted));
        socketHandlers.put(MessageType.I_UPDATE_GAME,
            new ClientInformHandler<MockGame>(clientData, MessageType.I_UPDATE_GAME, clientData::updateGame));
        socketHandlers.put(MessageType.I_GAME_FINISHED,
            new ClientInformHandler<GameResult>(clientData, MessageType.I_GAME_FINISHED, clientData::gameFinished));
    }
}
