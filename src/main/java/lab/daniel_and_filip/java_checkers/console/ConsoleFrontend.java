package lab.daniel_and_filip.java_checkers.console;

import java.util.ArrayList;
import java.util.Scanner;
import org.javatuples.Pair;

import lab.daniel_and_filip.java_checkers.lobby.GameResult;
import lab.daniel_and_filip.java_checkers.game.Game;
import lab.daniel_and_filip.java_checkers.game.Move;
import lab.daniel_and_filip.java_checkers.lobby.Player;
import lab.daniel_and_filip.java_checkers.lobby.Room;
import lab.daniel_and_filip.java_checkers.frontend.ClientActions;
import lab.daniel_and_filip.java_checkers.frontend.ClientDataInterface;
import lab.daniel_and_filip.java_checkers.frontend.ClientFrontendInterface;
import lab.daniel_and_filip.java_checkers.game.Board;
import lab.daniel_and_filip.java_checkers.lobby.GameOutcome;
import lab.daniel_and_filip.java_checkers.game.Piece;

public class ConsoleFrontend implements ClientFrontendInterface {
    
    private ClientActions actions;
    private Scanner scanner;
    private ClientDataInterface data;
    
    public ConsoleFrontend(ClientActions _actions){
        actions = _actions;
        scanner = new Scanner(System.console().reader());
        data = null;
    }
    
    @Override
    public void onClientReady(ClientActions actions, ClientDataInterface clientData){
        data = clientData;
    }
    
    @Override
    public String getName(){
        System.out.print("Insert your name:");
        return scanner.next();
    }

    @Override
    public Move getMove(){
        System.out.print("Move from:");
        String moveFrom = scanner.next();
        System.out.print("Move to:");
        String moveTo = scanner.next();
        return new Move(moveFrom,moveTo);
    }

    @Override
    public void onConnected(int playerId){
        System.out.println("Connected succesfully!");
        System.out.println("Player ID: "+Integer.toString(playerId));
        System.out.println("Welcome in Lobby!");
    }

    @Override
    public void onLobbyUpdated(ArrayList<Room.RoomHeader> rooms){
        if(!data.IsInRoom())
        System.out.println("Avaible rooms:");
        for(Room.RoomHeader room: rooms){
            System.out.println("Room ID: "+Integer.toString(room.id())
                +"\tHost Id: "+Integer.toString(room.playerHeaders().get(0).id())
                +"\tHost Name: "+room.playerHeaders().get(0).Name()
            );
        }
    }

    @Override
    public void onGameCreated(int gameId){
        System.out.println("Created game " + gameId);
        System.out.println("Waiting for another player to join...");
    }

    @Override
    public void onGameJoined(int gameId){
        System.out.println("Joined game " + gameId);
        System.out.println("Waiting for game to start...");
    }

    @Override
    public void onPlayerJoined(Player.PlayerHeader player){
        System.out.println("Player joined: ");
        System.out.println("Player ID: "+Integer.toString(player.id()));
        System.out.println("Player Name: "+player.Name());
        System.out.println("Game is ready to start...");
    }

    @Override
    public void onPlayerLeft(Player.PlayerHeader player){
        System.out.println("Player left: ");
        System.out.println("Player ID: "+Integer.toString(player.id()));
        System.out.println("Player Name: "+player.Name());
        System.out.println("If you weren't host, you become the new host of this game.");
        System.out.println("Waiting for another player to join...");
    }

    @Override
    public void onGameStarted(Game game){
        System.out.println("Game started!");
        drawBoard();
        if(data.isMyTurn()){
            sendMove(false);
        }
    }

    @Override
    public void onGameUpdated(Game game){
        drawBoard();
        if(data.isMyTurn()){
            sendMove(false);
        }
    }

    @Override
    public void onGameFinished(GameResult gameResult){
        drawBoard();
        System.out.println("Game finished!");
        for(Pair<Player.PlayerHeader, GameOutcome> outcomePair: gameResult.PlayerResults()){
            Player.PlayerHeader player = outcomePair.getValue0();
            GameOutcome outcome = outcomePair.getValue1();
            System.out.println("Player ID: "+Integer.toString(player.id())
                +"\tPlayer Name: "+player.Name()
                +"\tOutcome: "+outcome.toString()
            );
        }
        System.out.println("Returning to lobby...");
    }
    
    private Clr colorHelper(int i,int j,Piece p, int wi){
        if(i+j%2 == 0){
            if(0<=i && i<=7 && 0<=j && j<=7){
                return Clr.FL;
            }else{
                return Clr.L2;
            }
        }else{
             if(0<=i && i<=7 && 0<=j && j<=7){
                if(p==null){
                    return Clr.FD;
                }else{
                    if(p.wTeam()==wi){
                        return Clr.CW;
                    }else{
                        return Clr.CB;
                    }
                }
            }else{
                return Clr.L1;
            }
        }
        
    }

    private void drawBoard(){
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
        for(int j=-1;j<=boardSize;j++){
            bs += colorHelper(-1,j,null,wb[0]).a();
            if(j==-1 || j==boardSize)
                bs += "   ";
            else
                bs += "  " + ('1'+j)+"   ";
        }bs += Clr.R.a() + "\n";
        
        // Board center
        for(int i=-1;i<boardSize;i++){
            for(int k=0;k<3;k++){
                for(int j=-1;j<=boardSize;j++){
                    bs += colorHelper(i,j,pieces[i][j],wb[0]).a();
                    if(0<=j && j<=boardSize){
                        if(pieces[i][j]==null){
                            bs += pieceRows[k];
                        }else{
                            bs += "      ";
                        }
                    }else{
                        if(k==2){
                            bs += " " + ('A'+i) + " ";
                        }else{
                            bs += "   ";
                        }
                    }
                }
                bs += Clr.R.a() + "\n";
            }
        }
        
        // Bottom digits
        for(int j=-1;j<=boardSize;j++){
            bs += colorHelper(8,j,null,wb[0]).a();
            if(j==-1 || j==boardSize)
                bs += "   ";
            else
                bs += "  " + ('1'+j)+"   ";
        }bs += Clr.R.a() + "\n";
        
        System.out.print(bs);
    }

    private void sendMove(boolean repeat){
        if(repeat){
            System.out.println("Invalid move, try again!");
        }else{
            System.out.println("It's your turn! Send your move!");
        }
        Move move = getMove();
        actions.sendMove(move);
    }
}
