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
import lab.daniel_and_filip.java_checkers.frontend.ClientDataInterface;
import lab.daniel_and_filip.java_checkers.frontend.ClientFrontendInterface;
import  lab.daniel_and_filip.java_checkers.game.Game;
import lab.daniel_and_filip.java_checkers.lobby.Room;

class ClientWaitingStateTest {
    @Test
    void clientDataInterfaceReportsRoomAndGameLifecycle(){
        ClientData clientData = new ClientData(new TestFrontend());
        ClientDataInterface frontendData = clientData;

        assertEquals(false, frontendData.IsInRoom());
        assertEquals(false, frontendData.IsGameStarted());

        Room.RoomHeader createdRoom = new Room.RoomHeader(3, new ArrayList<>(), false);
        clientData.gameCreated(createdRoom);
        assertSame(createdRoom, clientData.currentRoom);
        assertEquals(true, frontendData.IsInRoom());
        assertEquals(false, frontendData.IsGameStarted());

        clientData.gameStarted(new Game());
        assertEquals(true, frontendData.IsInRoom());
        assertEquals(true, frontendData.IsGameStarted());

        clientData.gameLeft(false);
        assertEquals(true, frontendData.IsInRoom());
        assertEquals(true, frontendData.IsGameStarted());

        clientData.gameLeft(true);
        assertEquals(false, frontendData.IsInRoom());
        assertEquals(false, frontendData.IsGameStarted());

        Room.RoomHeader joinedRoom = new Room.RoomHeader(4, new ArrayList<>(), false);
        clientData.gameJoined(joinedRoom);
        assertSame(joinedRoom, clientData.currentRoom);
        assertEquals(true, frontendData.IsInRoom());
        assertEquals(false, frontendData.IsGameStarted());

        clientData.gameStarted(new Game());
        clientData.gameFinished(null);
        assertEquals(false, frontendData.IsInRoom());
        assertEquals(false, frontendData.IsGameStarted());
    }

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

        Room.RoomHeader room = rooms.get(0);
        for(MessageType messageType : new MessageType[]{
                MessageType.I_CREATE_GAME,
                MessageType.I_JOIN_GAME,
                MessageType.I_PLAYER_JOINED,
                MessageType.I_PLAYER_LEFT
        }){
            state.getHandler(messageType)
                .handle(new Message(messageType, new MessageData<>(room)), null, state);
            assertSame(room, clientData.currentRoom);
        }

        Game game = new Game();
        state.getHandler(MessageType.I_GAME_STARTED)
            .handle(new Message(MessageType.I_GAME_STARTED, new MessageData<>(game)), null, state);
        assertSame(game, clientData.game);
        assertSame(game, frontend.startedGame);
    }

    private static class TestFrontend implements ClientFrontendInterface {
        private int connectedPlayerId;
        private ArrayList<Room.RoomHeader> rooms;
        private Game startedGame;

        @Override
        public String getName(){
            return "test";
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
        public void onGameStarted(Game game){
            startedGame = game;
        }
    }
}
