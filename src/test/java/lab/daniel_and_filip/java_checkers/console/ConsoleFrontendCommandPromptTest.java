package lab.daniel_and_filip.java_checkers.console;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import lab.daniel_and_filip.java_checkers.client.ClientData;
import lab.daniel_and_filip.java_checkers.frontend.ClientActions;
import lab.daniel_and_filip.java_checkers.game.Game;
import lab.daniel_and_filip.java_checkers.game.Move;
import lab.daniel_and_filip.java_checkers.lobby.Room;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

class ConsoleFrontendCommandPromptTest {
    @Test
    void showsCommandsForRoomCreationAndBothGameTurnStates(){
        InputStream originalInput = System.in;
        PrintStream originalOutput = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setIn(new ByteArrayInputStream(new byte[0]));
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));

        try{
            ConsoleFrontend frontend = new ConsoleFrontend();
            ClientData data = new ClientData(frontend);
            frontend.onClientReady(new NoOpClientActions(), data);

            data.connected(7);
            data.gameCreated(new Room.RoomHeader(0, new ArrayList<>(), false));
            data.gameStarted(new Game(7, 8));
            data.updateGame(new Game(8, 7));

            String printed = output.toString(StandardCharsets.UTF_8);
            assertTrue(printed.contains("Room (start | leave | quit) >"), printed);
            assertTrue(printed.contains("Game (move <fromTile> <toTile> | leave | quit) >"), printed);
            assertTrue(printed.contains("Game [waiting for opponent] (leave | quit) >"), printed);
        }finally{
            System.setIn(originalInput);
            System.setOut(originalOutput);
        }
    }

    private static class NoOpClientActions implements ClientActions {
        @Override
        public void createGame(){}

        @Override
        public void joinGame(int roomId){}

        @Override
        public void leaveGame(){}

        @Override
        public void startGame(){}

        @Override
        public void sendMove(Move move){}

        @Override
        public void disconnect(){}
    }
}
