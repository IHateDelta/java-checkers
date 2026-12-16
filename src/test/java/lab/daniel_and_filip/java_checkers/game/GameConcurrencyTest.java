package lab.daniel_and_filip.java_checkers.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import lab.daniel_and_filip.java_checkers.communication.Message;
import lab.daniel_and_filip.java_checkers.communication.MessageData;
import lab.daniel_and_filip.java_checkers.communication.MessageType;
import lab.daniel_and_filip.java_checkers.exceptions.GameException;
import org.junit.jupiter.api.Test;

public class GameConcurrencyTest {

    @Test
    public void onlyOneConcurrentMoveForTheCurrentTurnIsAccepted() throws InterruptedException {
        Game game = new Game(0, 1);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger acceptedMoves = new AtomicInteger();

        Runnable move = () -> {
            ready.countDown();
            try{
                start.await();
                if(!game.makeAMove(0, new Move(2, 0, 3, 1))){
                    acceptedMoves.incrementAndGet();
                }
            }catch(GameException ignored){
                // A competing request may arrive after the accepted move advances the turn.
            }catch(InterruptedException e){
                Thread.currentThread().interrupt();
            }
        };

        Thread first = new Thread(move);
        Thread second = new Thread(move);
        first.start();
        second.start();
        ready.await();
        start.countDown();
        first.join();
        second.join();

        assertEquals(1, acceptedMoves.get());
        assertEquals(1, game.getCurrentPlayerId());
    }

    @Test
    public void gameCopiesHaveIndependentBoardAndTurnState() throws GameException {
        Game game = new Game(0, 1);
        Game snapshot = new Game(game);

        assertFalse(game.makeAMove(0, new Move(2, 0, 3, 1)));

        assertEquals(0, snapshot.getCurrentPlayerId());
        assertFalse(snapshot.makeAMove(0, new Move(2, 0, 3, 1)));
        assertEquals(1, game.getCurrentPlayerId());
        assertEquals(1, snapshot.getCurrentPlayerId());
    }

    @Test
    public void moveFromPlayerWhoseTurnItIsNotIsRejected() throws GameException {
        Game game = new Game(0, 1);

        assertFalse(game.makeAMove(0, new Move(2, 0, 3, 1)));
        assertThrows(GameException.class,
            () -> game.makeAMove(0, new Move(2, 2, 3, 3)));
        assertEquals(1, game.getCurrentPlayerId());
        assertFalse(game.makeAMove(1, new Move(5, 1, 4, 0)));
        assertEquals(0, game.getCurrentPlayerId());
    }

    @Test
    public void gameStartedMessageCanBeSerialized() throws Exception {
        Message message = new Message(
            MessageType.I_GAME_STARTED,
            new MessageData<>(new Game(0, 1)));
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try(ObjectOutputStream output = new ObjectOutputStream(bytes)){
            output.writeObject(message);
        }

        try(ObjectInputStream input = new ObjectInputStream(
                new ByteArrayInputStream(bytes.toByteArray()))){
            Message received = (Message)input.readObject();
            assertEquals(MessageType.I_GAME_STARTED, received.getType());
        }
    }
}
