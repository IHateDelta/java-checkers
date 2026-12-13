package lab.daniel_and_filip.java_checkers.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.io.ByteArrayOutputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import org.junit.jupiter.api.Test;

import lab.daniel_and_filip.java_checkers.communication.Message;
import lab.daniel_and_filip.java_checkers.communication.MessageData;
import lab.daniel_and_filip.java_checkers.communication.MessageType;
import lab.daniel_and_filip.java_checkers.lobby.Lobby;

class ServerStateTest {
    @Test
    void sharesLobbyAndMovesClientsThroughRoomStates() throws Exception{
        ServerData serverData = new ServerData();
        ServerClientData host = createClient(serverData);
        ServerClientData guest = createClient(serverData);

        assertSame(serverData.getLobby(), serverData.getLobby());
        host.handle(message(MessageType.SET_NAME, "host"));
        guest.handle(message(MessageType.SET_NAME, "guest"));
        assertEquals(2, serverData.getLobby().getHeader().playerHeaders().size());

        host.handle(message(MessageType.CREATE_GAME, true));
        int roomId = host.getRoomId();
        assertInstanceOf(ServerWaitingInGameState.class, host.getState());

        guest.handle(message(MessageType.JOIN_GAME, roomId));
        assertEquals(2, serverData.getLobby().getRoomPlayers(roomId).size());
        assertInstanceOf(ServerWaitingInGameState.class, guest.getState());

        host.handle(message(MessageType.START_GAME, true));
        assertInstanceOf(ServerGameState.class, host.getState());
        assertInstanceOf(ServerGameState.class, guest.getState());

        host.handle(message(MessageType.LEAVE_GAME, true));
        assertInstanceOf(ServerLobbyState.class, host.getState());
        assertInstanceOf(ServerLobbyState.class, guest.getState());
        assertEquals(0, serverData.getLobby().getHeader().roomHeaders().size());

        serverData.disconnect(host);
        serverData.disconnect(guest);
        Lobby.LobbyHeader lobbyHeader = serverData.getLobby().getHeader();
        assertEquals(0, lobbyHeader.playerHeaders().size());
    }

    private ServerClientData createClient(ServerData serverData) throws Exception{
        ObjectOutputStream out = new ObjectOutputStream(new ByteArrayOutputStream());
        ServerClientData client = new ServerClientData(new Socket(), out);
        client.setState(new ServerStartingState(serverData, client));
        return client;
    }

    private static Message message(MessageType type, java.io.Serializable data){
        return new Message(type, new MessageData<>(data));
    }
}
