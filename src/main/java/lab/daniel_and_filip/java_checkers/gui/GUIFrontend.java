package lab.daniel_and_filip.java_checkers.gui;

import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Scanner;
import org.javatuples.Pair;

import javafx.stage.Stage;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import lab.daniel_and_filip.java_checkers.console.Clr;
import lab.daniel_and_filip.java_checkers.frontend.ClientActions;
import lab.daniel_and_filip.java_checkers.frontend.ClientDataInterface;
import lab.daniel_and_filip.java_checkers.frontend.ClientFrontendInterface;
import lab.daniel_and_filip.java_checkers.game.Board;
import lab.daniel_and_filip.java_checkers.game.Game;
import lab.daniel_and_filip.java_checkers.game.Move;
import lab.daniel_and_filip.java_checkers.game.Piece;
import lab.daniel_and_filip.java_checkers.lobby.GameOutcome;
import lab.daniel_and_filip.java_checkers.lobby.GameResult;
import lab.daniel_and_filip.java_checkers.lobby.Player;
import lab.daniel_and_filip.java_checkers.lobby.Room;

public class GUIFrontend implements ClientFrontendInterface {
    private volatile ClientActions actions;
    private volatile ClientDataInterface data;

    private final Stage stage;
    private Scene currentScene;
    private final NamePane namePane = new NamePane();
    private final LobbyPane lobbyPane = new LobbyPane();
    
    public GUIFrontend(Stage _stage){
        actions = null;
        data = null;
        stage = _stage;
        Platform.runLater(() -> {
            stage.setTitle("Java Checkers");
            stage.setMinHeight(800);
            stage.setMinWidth(800);
            stage.show();

            currentScene = new Scene(namePane,800,800);
            stage.setScene(currentScene);
        });
    }

    @Override
    public String getName(){
        return namePane.waitForName();
    } 

    @Override
    public void onClientReady(ClientActions clientActions, ClientDataInterface clientData){
        actions = clientActions;
        data = clientData;
    }

    @Override
    public void onConnected(int playerId){
        System.out.println("Connected to server as player " + playerId);
        Platform.runLater(() -> {
            currentScene = new Scene(lobbyPane,800,800);
            stage.setScene(currentScene);
            lobbyPane.setActions(actions);
        });
        
    }

    @Override
    public void onLobbyUpdated(ArrayList<Room.RoomHeader> rooms){
        ClientDataInterface clientData = data;
        if(clientData == null || clientData.IsInRoom()){
            return;
        }

        StringBuilder update = new StringBuilder("Available rooms:");
        boolean foundRoom = false;
        for(Room.RoomHeader room : rooms){
            if(room.started() || room.playerHeaders().size() >= 2){
                continue;
            }
            foundRoom = true;
            update.append(System.lineSeparator())
                .append("Room ID: ").append(room.id());
            if(!room.playerHeaders().isEmpty()){
                Player.PlayerHeader host = room.playerHeaders().get(0);
                update.append("\tHost ID: ").append(host.id())
                    .append("\tHost name: ").append(host.Name());
            }
        }
        if(!foundRoom){
            update.append(System.lineSeparator()).append("No rooms available.");
        }
        printLine(update.toString());
        printCommand();
    }

    @Override
    public void onGameCreated(int gameId){
        printLine("Created room " + gameId + ". Waiting for another player to join...");
        printCommand();
    }

    @Override
    public void onGameJoined(int gameId){
        printLine("Joined room " + gameId + ". Waiting for the game to start...");
        printCommand();
    }

    @Override
    public void onPlayerJoined(Player.PlayerHeader player){
        printLine(player.Name() + " joined the room. The game is ready to start.");
        printCommand();
    }

    @Override
    public void onPlayerLeft(Player.PlayerHeader player){
        printLine(player.Name() + " left the room.\n If you weren't host you become one. \n Waiting for another player to join...");
        printCommand();
    }

    @Override
    public void onGameStarted(Game game){
        printLine("Game started.");
        drawBoard();
        printCommand();
    }

    @Override
    public void onGameUpdated(Game game){
        drawBoard();
        printCommand();
    }

    @Override
    public void onGameFinished(GameResult gameResult){
        drawBoard();
        printLine("Game finished!");
        for(Pair<Player.PlayerHeader, GameOutcome> outcomePair : gameResult.PlayerResults()){
            Player.PlayerHeader player = outcomePair.getValue0();
            GameOutcome outcome = outcomePair.getValue1();
            printLine("Player ID: " + player.id() + "\tPlayer name: " + player.Name()
                + "\tOutcome: " + outcome);
        }
        printLine("Returning to the lobby.");
        printCommand();
    }

    @Override
    public void onGameLeft(boolean accepted){
        if(accepted){
            printLine("Left the room.");
        }else{
            printLine("Could not leave the room.");
        }
        printCommand();
    }

    @Override
    public void onStartGame(boolean accepted){
        if(!accepted){
            printLine("Could not start the game. The room may need another player.");
        }
        printCommand();
    }

    @Override
    public void onMoveSent(boolean accepted){
        if(!accepted){
            printLine("Move rejected. Check the move and try again.");
        }
        printCommand();
    }

    private void readCommands(){
        // while(true){
        //     if(!scanner.hasNextLine()){
        //         return;
        //     }

        //     String line = scanner.nextLine().trim();
        //     if(line.isEmpty()){
        //         continue;
        //     }
        //     try{
        //         if(!handleCommand(line.split("\\s+"))){
        //             return;
        //         }
        //     }catch(UncheckedIOException e){
        //         printLine("Connection lost while sending command: " + e.getCause().getMessage());
        //         return;
        //     }
        // }
    }

    private boolean handleCommand(String[] command){
        ClientDataInterface clientData = data;
        ClientActions clientActions = actions;

        if(command.length == 1 && command[0].equalsIgnoreCase("quit")){
            clientActions.disconnect();
            return false;
        }
        if(clientData.IsGameStarted()){
            handleGameCommand(command, clientData, clientActions);
        }else if(clientData.IsInRoom()){
            handleRoomCommand(command, clientActions);
        }else{
            handleLobbyCommand(command, clientActions);
        }
        return true;
    }

    private void handleLobbyCommand(String[] command, ClientActions clientActions){
        if(command.length == 1 && command[0].equalsIgnoreCase("create")){
            clientActions.createGame();
        }else if(command.length == 2 && command[0].equalsIgnoreCase("join")){
            try{
                clientActions.joinGame(Integer.parseInt(command[1]));
            }catch(NumberFormatException e){
                printLine("Room ID must be a number.");
                printCommand();
            }
        }else{
            printLine("Use 'create', 'join <roomId>', or 'quit'.");
            printCommand();
        }
    }

    private void handleRoomCommand(String[] command, ClientActions clientActions){
        if(command.length == 1 && command[0].equalsIgnoreCase("start")){
            clientActions.startGame();
        }else if(command.length == 1 && command[0].equalsIgnoreCase("leave")){
            clientActions.leaveGame();
        }else{
            printLine("Use 'start', 'leave', or 'quit'.");
            printCommand();
        }
    }

    private void handleGameCommand(String[] command, ClientDataInterface clientData,
            ClientActions clientActions){
        if(command.length == 1 && command[0].equalsIgnoreCase("leave")){
            clientActions.leaveGame();
            return;
        }
        if(command.length != 3 || !command[0].equalsIgnoreCase("move")
                || !isCoordinate(command[1]) || !isCoordinate(command[2])){
            printLine("Use 'move <from> <to>' (for example: move A3 B4), 'leave', or 'quit'.");
            printCommand();
            return;
        }
        if(!clientData.isMyTurn()){
            printLine("It is not your turn yet.");
            printCommand();
            return;
        }
        clientActions.sendMove(new Move(command[1], command[2]));
    }

    private boolean isCoordinate(String coordinate){
        return coordinate.matches("(?i)[a-h][1-8]");
    }

    private Clr colorHelper(int i, int j, Piece[][] pieces, int wi) {
        if ((i + j) % 2 != 0) {
            if (0 <= i && i <= 7 && 0 <= j && j <= 7) {
                return Clr.FL;
            } else {
                return Clr.L2;
            }
        } else {
            if (0 <= i && i <= 7 && 0 <= j && j <= 7) {
                if (pieces == null || pieces[i][j] == null) {
                    return Clr.FD;
                } else {
                    if (pieces[i][j].wTeam() == wi) {
                        return Clr.CW;
                    } else {
                        return Clr.CB;
                    }
                }
            } else {
                return Clr.L1;
            }
        }
    }
    
    private void drawBoard() {
        Board board = data.getBoard();
        Piece[][] pieces = board.getPieces();
        int boardSize = 8;
        int[] wb = data.getWhiteBlack();

        boolean playerWhite = (wb[0] == data.getMyId());

        String[] pieceRows = {
            "  ▄▄  ",
            " ████ ",
            "  ▀▀  "
        };

        String bs = "\n";

        bs += Clr.HD.a();
        bs += " ".repeat(14) +"OPPONENT SIDE - " + (playerWhite ? "BLACK" : "WHITE") + " BASE" + " ".repeat(14);
        bs += Clr.R.a() + "\n";

        // Top digits
        for (int y = -1; y <= boardSize; y++) {
            int j = playerWhite ? boardSize - 1 - y : y;

            bs += colorHelper(playerWhite ? boardSize : -1, j, null, wb[0]).a();
            if (j == -1 || j == boardSize) {
                bs += "   ";
            } else {
                bs += "  " + (char) ('A' + j) + "   ";
            }
        }
        bs += Clr.R.a() + "\n";

        // Board center
        for (int x = 0; x < boardSize; x++) {
            for (int k = 0; k < 3; k++) {
                for (int y = -1; y <= boardSize; y++) {
                    int i = playerWhite ? boardSize - 1 - x : x;
                    int j = playerWhite ? boardSize - 1 - y : y;

                    bs += colorHelper(i, j, pieces, wb[0]).a();
                    if (0 <= j && j < boardSize) {
                        if (pieces != null && pieces[i][j] != null) {
                            bs += pieceRows[k];
                        } else {
                            bs += "      ";
                        }
                    } else {
                        if (k == 1) {
                            bs += " " + (char) ('1' + i) + " ";
                        } else {
                            bs += "   ";
                        }
                    }
                }
                bs += Clr.R.a() + "\n";
            }
        }

        // Bottom digits
        for (int y = -1; y <= boardSize; y++) {
            int j = playerWhite ? boardSize - 1 - y : y;

            bs += colorHelper(playerWhite ? -1 : boardSize, j, null, wb[0]).a();
            if (j == -1 || j == boardSize) {
                bs += "   ";
            } else {
                bs += "  " + (char) ('A' + j) + "   ";
            }
        }
        bs += Clr.R.a() + "\n";

        bs += Clr.HD.a();
        bs += " ".repeat(16) +"YOUR SIDE - " + (playerWhite ? "WHITE" : "BLACK") + " BASE" + " ".repeat(16);
        bs += Clr.R.a() + "\n";

        printLine(bs);
    }
    

    private void printPrompt(String text){
        // synchronized(outputLock){
        //     System.out.print(Clr.CM.a() + text + Clr.R.a());
        //     System.out.flush();
        // }
    }

    private void printCommand(){
        ClientDataInterface clientData = data;
        if(!clientData.IsInRoom()){
            printPrompt("Lobby (create | join <roomId> | quit) >");
        }else if(!clientData.IsGameStarted()){
            printPrompt("Room (start | leave | quit) >");
        }else if(clientData.isMyTurn()){
            printPrompt("Game (move <fromTile> <toTile> | leave | quit) >");
        }else{
            printPrompt("Game [waiting for opponent] (leave | quit) >");
        }
    }

    private void printLine(String text){
            // synchronized(outputLock){
            //     System.out.println("\n" + Clr.PR.a() + text + Clr.R.a());
            // }
        }
}