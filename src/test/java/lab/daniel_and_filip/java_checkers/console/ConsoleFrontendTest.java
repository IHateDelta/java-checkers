package lab.daniel_and_filip.java_checkers.console;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import lab.daniel_and_filip.java_checkers.client.ClientData;
import lab.daniel_and_filip.java_checkers.frontend.ClientActions;
import lab.daniel_and_filip.java_checkers.frontend.ClientFrontendInterface;
import lab.daniel_and_filip.java_checkers.game.Game;
import lab.daniel_and_filip.java_checkers.game.Move;
import org.junit.jupiter.api.Test;

class ConsoleFrontendTest {
    @Test
    void acceptsLobbyRoomAndGameCommandsWithoutBlockingTheCaller() throws InterruptedException {
        InputStream originalInput = System.in;
        System.setIn(new ByteArrayInputStream(
            "player\ncreate\nleave\njoin 7\nstart\nmove A3 B4\nleave\n"
                .getBytes(StandardCharsets.UTF_8)));

        try{
            ConsoleFrontend frontend = new ConsoleFrontend();
            assertEquals("player", frontend.getName());

            ClientData data = new ClientData(new TestFrontend());
            CountDownLatch commandsHandled = new CountDownLatch(6);
            ClientActions actions = new ClientActions() {
                @Override
                public void createGame(){
                    data.gameCreated(3);
                    commandsHandled.countDown();
                }

                @Override
                public void joinGame(int roomId){
                    data.gameJoined(roomId);
                    commandsHandled.countDown();
                }

                @Override
                public void leaveGame(){
                    data.gameLeft(true);
                    commandsHandled.countDown();
                }

                @Override
                public void startGame(){
                    data.gameStarted(new Game(0, 1));
                    commandsHandled.countDown();
                }

                @Override
                public void sendMove(Move move){
                    commandsHandled.countDown();
                }
            };

            frontend.onClientReady(actions, data);

            assertTrue(commandsHandled.await(5, TimeUnit.SECONDS));
            assertEquals(0, commandsHandled.getCount());
            assertFalse(data.IsInRoom());
            assertFalse(data.IsGameStarted());
        }finally{
            System.setIn(originalInput);
        }
    }

    private static class TestFrontend implements ClientFrontendInterface {
        @Override
        public String getName(){
            return "test";
        }

        @Override
        public Move getMove(){
            return new Move(0, 0, 0, 0);
        }
    }
}
