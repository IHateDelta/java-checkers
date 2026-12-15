package lab.daniel_and_filip.java_checkers.frontend;

import lab.daniel_and_filip.java_checkers.mockgame.MockMove;

public interface ClientActions {
    void createGame();

    void joinGame(int roomId);

    void leaveGame();

    void startGame();

    void sendMove(MockMove move);
}
