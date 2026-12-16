package lab.daniel_and_filip.java_checkers.console;

import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Scanner;

import org.javatuples.Pair;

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

public class ConsoleFrontend implements ClientFrontendInterface {
    private final Scanner scanner = new Scanner(System.in);
    private final Object outputLock = new Object();
    private volatile ClientActions actions;
    private volatile ClientDataInterface data;

    @Override
    public String getName(){
        printPrompt("Insert your name:");
        return scanner.nextLine().trim();
    }

    @Override
    public Move getMove(){
        printPrompt("Move from:");
        String moveFrom = scanner.nextLine().trim();
        printPrompt("Move to:");
        String moveTo = scanner.nextLine().trim();
        return new Move(moveFrom, moveTo);
    }

    @Override
    public void onClientReady(ClientActions clientActions, ClientDataInterface clientData){
        actions = clientActions;
        data = clientData;

        Thread inputThread = new Thread(this::readCommands, "checkers-console-input");
        inputThread.setDaemon(true);
        inputThread.start();
    }

    @Override
    public void onConnected(int playerId){
        printLine("Connected successfully!");
        printLine("Player ID: " + playerId);
        printLine("Welcome to the lobby.");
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
    }

    @Override
    public void onGameCreated(int gameId){
        printLine("Created room " + gameId + ". Waiting for another player to join...");
    }

    @Override
    public void onGameJoined(int gameId){
        printLine("Joined room " + gameId + ". Waiting for the game to start...");
    }

    @Override
    public void onPlayerJoined(Player.PlayerHeader player){
        printLine(player.Name() + " joined the room. The game is ready to start.");
    }

    @Override
    public void onPlayerLeft(Player.PlayerHeader player){
        printLine(player.Name() + " left the room. Waiting for another player to join...");
    }

    @Override
    public void onGameStarted(Game game){
        printLine("Game started.");
        drawBoard();
        printTurnPrompt();
    }

    @Override
    public void onGameUpdated(Game game){
        drawBoard();
        printTurnPrompt();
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
    }

    @Override
    public void onGameLeft(boolean accepted){
        printLine(accepted ? "Left the room." : "Could not leave the room.");
    }

    @Override
    public void onStartGame(boolean accepted){
        if(!accepted){
            printLine("Could not start the game. The room may need another player.");
        }
    }

    @Override
    public void onMoveSent(boolean accepted){
        if(!accepted){
            printLine("Move rejected. Check the move and try again.");
        }
    }

    private void readCommands(){
        while(true){
            printPrompt(commandPrompt());
            if(!scanner.hasNextLine()){
                return;
            }

            String line = scanner.nextLine().trim();
            if(line.isEmpty()){
                continue;
            }
            try{
                if(!handleCommand(line.split("\\s+"))){
                    return;
                }
            }catch(UncheckedIOException e){
                printLine("Connection lost while sending command: " + e.getCause().getMessage());
                return;
            }
        }
    }

    private String commandPrompt(){
        ClientDataInterface clientData = data;
        if(clientData.IsGameStarted()){
            return "Game (move <from> <to> | leave | quit)> ";
        }
        if(clientData.IsInRoom()){
            return "Room (start | leave | quit)> ";
        }
        return "Lobby (create | join <roomId> | quit)> ";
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
            }
        }else{
            printLine("Use 'create', 'join <roomId>', or 'quit'.");
        }
    }

    private void handleRoomCommand(String[] command, ClientActions clientActions){
        if(command.length == 1 && command[0].equalsIgnoreCase("start")){
            clientActions.startGame();
        }else if(command.length == 1 && command[0].equalsIgnoreCase("leave")){
            clientActions.leaveGame();
        }else{
            printLine("Use 'start', 'leave', or 'quit'.");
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
            return;
        }
        if(!clientData.isMyTurn()){
            printLine("It is not your turn yet.");
            return;
        }
        clientActions.sendMove(new Move(command[1], command[2]));
    }

    private boolean isCoordinate(String coordinate){
        return coordinate.matches("(?i)[a-h][1-8]");
    }

    private void printTurnPrompt(){
        ClientDataInterface clientData = data;
        printLine(clientData.isMyTurn()
            ? "It's your turn. Enter 'move <from> <to>'."
            : "Waiting for the other player.");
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
    
    /*
    private void drawBoard(){
        Board board = data.getBoard();
        if(board == null){
            printLine("Board is not available.");
            return;
        }
        Piece[][] pieces = board.getPieces();
        int[] wb = data.getWhiteBlack();
        StringBuilder rendered = new StringBuilder("   A  B  C  D  E  F  G  H\n");
        for(int row = pieces.length - 1; row >= 0; row--){
            rendered.append(row + 1).append(' ');
            for(int column = 0; column < pieces[row].length; column++){
                Piece piece = pieces[row][column];
                Clr color = piece == null
                    ? ((row + column) % 2 == 0 ? Clr.FD : Clr.FL)
                    : (piece.wTeam() == wb[0] ? Clr.CW : Clr.CB);
                String marker = piece == null
                    ? "   "
                    : (piece.wTeam() == wb[0] ? " W " : " B ");
                rendered.append(color.a()).append(marker).append(Clr.R.a());
            }
            rendered.append(' ').append(row + 1).append('\n');
        }
        rendered.append("   A  B  C  D  E  F  G  H");
        printLine(rendered.toString());
    }
    */

    
    private void drawBoard() {
        Board board = data.getBoard();
        Piece[][] pieces = board.getPieces();
        int boardSize = 8;
        int[] wb = data.getWhiteBlack();

        String[] pieceRows = {
            "  ▄▄  ",
            " ████ ",
            "  ▀▀  "
        };

        String bs = "";

        // Top digits
        for (int j = -1; j <= boardSize; j++) {
            bs += colorHelper(-1, j, null, wb[0]).a();
            if (j == -1 || j == boardSize) {
                bs += "   ";
            } else {
                bs += "  " + (char) ('A' + j) + "   ";
            }
        }
        bs += Clr.R.a() + "\n";

        // Board center
        for (int i = 0; i < boardSize; i++) {
            for (int k = 0; k < 3; k++) {
                for (int j = -1; j <= boardSize; j++) {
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
        for (int j = -1; j <= boardSize; j++) {
            bs += colorHelper(8, j, null, wb[0]).a();
            if (j == -1 || j == boardSize) {
                bs += "   ";
            } else {
                bs += "  " + (char) ('A' + j) + "   ";
            }
        }
        bs += Clr.R.a() + "\n";

        printLine(bs);
    }
    

    private void printPrompt(String text){
        synchronized(outputLock){
            System.out.println(Clr.PR.a() + text + Clr.R.a());
        }
    }

    private void printLine(String text){
        synchronized(outputLock){
            System.out.println(text);
        }
    }
}