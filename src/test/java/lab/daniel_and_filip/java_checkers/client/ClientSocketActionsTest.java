package lab.daniel_and_filip.java_checkers.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import org.junit.jupiter.api.Test;

import lab.daniel_and_filip.java_checkers.communication.Message;
import lab.daniel_and_filip.java_checkers.communication.MessageType;
import  lab.daniel_and_filip.java_checkers.game.Move;

class ClientSocketActionsTest {
    @Test
    void sendsUserActionsAsProtocolMessages() throws Exception{
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ClientSocketActions actions = new ClientSocketActions(new ObjectOutputStream(bytes));

        actions.createGame();
        actions.joinGame(12);
        actions.leaveGame();
        actions.startGame();
        Move move = new Move(0,0,0,0);
        actions.sendMove(move);
        actions.disconnect();

        try(ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))){
            assertMessage(in, MessageType.CREATE_GAME, null);
            assertMessage(in, MessageType.JOIN_GAME, 12);
            assertMessage(in, MessageType.LEAVE_GAME, null);
            assertMessage(in, MessageType.START_GAME, null);
            assertMessage(in, MessageType.SEND_MOVE, move);
        }
    }

    private void assertMessage(ObjectInputStream in, MessageType type, Object data) throws Exception{
        Message message = (Message)in.readObject();
        assertEquals(type, message.getType());
        if(data == null){
            assertNull(message.getData());
        }else if(data instanceof Move){
            assertInstanceOf(Move.class, message.getData().getRawData());
        }else{
            assertEquals(data, message.getData().getRawData());
        }
    }
}
