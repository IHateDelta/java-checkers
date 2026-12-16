package lab.daniel_and_filip.java_checkers.frontend;

import lab.daniel_and_filip.java_checkers.game.Board;

public interface ClientDataInterface {
    boolean IsInRoom();

    boolean IsGameStarted();

    Board getBoard();

    boolean isMyTurn();

    int getMyId();
    
    int[] getWhiteBlack();
}
