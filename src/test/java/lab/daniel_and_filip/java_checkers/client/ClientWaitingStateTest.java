package lab.daniel_and_filip.java_checkers.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

import lab.daniel_and_filip.java_checkers.communication.Message;
import lab.daniel_and_filip.java_checkers.communication.MessageData;
import lab.daniel_and_filip.java_checkers.communication.MessageRequest;
import lab.daniel_and_filip.java_checkers.communication.MessageSender;
import lab.daniel_and_filip.java_checkers.communication.MessageType;
import lab.daniel_and_filip.java_checkers.frontend.ClientFrontendInterface;
import lab.daniel_and_filip.java_checkers.mockgame.MockGame;
import lab.daniel_and_filip.java_checkers.mockgame.MockMove;
import lab.daniel_and_filip.java_checkers.lobby.Room;

class ClientWaitingStateTest {
    @Test
    void registersAndStoresServerInformMessages(){
        TestFrontend frontend = new TestFrontend();
        ClientData clientData = new ClientData(frontend);
        ClientWaitingState state = new ClientWaitingState(clientData);

        for(MessageType messageType : MessageType.values()){
            if(messageType.getSender() == MessageSender.SERVER
                && messageType.getRequest() == MessageRequest.INFORM){
                assertNotNull(state.getHandler(messageType));
                assertEquals(messageType, state.getHandler(messageType).getType());
            }
        }

        assertSame(state, state.getHandler(MessageType.I_CONNECT)
            .handle(new Message(MessageType.I_CONNECT, new MessageData<>(7)), null, state));
        assertEquals(7, clientData.playerId);
        assertEquals(7, frontend.connectedPlayerId);

        ArrayList<Room.RoomHeader> rooms = new ArrayList<>();
        rooms.add(new Room.RoomHeader(3, new ArrayList<>(), false));
        state.getHandler(MessageType.I_UPDATE_LOBBY)
            .handle(new Message(MessageType.I_UPDATE_LOBBY, new MessageData<>(rooms)), null, state);
        assertSame(rooms, clientData.rooms);
        assertSame(rooms, frontend.rooms);

        MockGame game = new MockGame();
        state.getHandler(MessageType.I_GAME_STARTED)
            .handle(new Message(MessageType.I_GAME_STARTED, new MessageData<>(game)), null, state);
        assertSame(game, clientData.game);
        assertSame(game, frontend.startedGame);
    }

    private static class TestFrontend implements ClientFrontendInterface {
        private int connectedPlayerId;
        private ArrayList<Room.RoomHeader> rooms;
        private MockGame startedGame;

        @Override
        public String getName(){
            return "test";
        }

        @Override
        public MockMove getMove(){
            return new MockMove();
        }

        @Override
        public void onConnected(int playerId){
            connectedPlayerId = playerId;
        }

        @Override
        public void onLobbyUpdated(ArrayList<Room.RoomHeader> rooms){
            this.rooms = rooms;
        }

        @Override
        public void onGameStarted(MockGame game){
            startedGame = game;
        }
    }
}
