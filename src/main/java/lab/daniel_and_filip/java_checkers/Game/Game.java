package lab.daniel_and_filip.java_checkers.Game;

import java.io.Serializable;

import lab.daniel_and_filip.java_checkers.Board.Board;
import lab.daniel_and_filip.java_checkers.exceptions.GameOverException;

public class Game implements Serializable {

    private Board board;
    private int[] players = new int[2];
    private int turn = 0;
    private int turnCounter = 0;
    private int winner = -1;

    public Game() {
        board = new Board();
        players[0] = 0;
        players[1] = 1;
    }
    public Game(final int playerId1, final int playerId2) {
        board = new Board(playerId1, playerId2);
        players[0] = playerId1;
        players[1] = playerId2;
    }
    Game(Board board, int[] players, int turn, int turnCounter, int winner){
        this.board = board;
        this.players = players;
        this.turn = turn;
        this.turnCounter = turnCounter;
        this.winner = winner;
    }
    public Game copy() {
        return new Game(board, players, turn, turnCounter, winner);
    }

    private void nextTurn() {
        turn = 1 - turn;
        turnCounter++;
    }
    
    public synchronized int getCurrentPlayerId() {
        return players[turn];
    }
    /** @return winners game id (order they joined the game) */
    public synchronized int getWinner() {
        return winner;
    }
    public synchronized int getWinerId() {
        return players[winner];
    }

    /**
     *
     * @param playerId
     * @param move
     * @return was moving succesful
     */
    public synchronized Boolean makeAMove(final int playerId, final Move move)
            throws GameOverException {
        if (winner != -1) {
            throw new GameOverException();
        }
        if (board.move(playerId, move)) {
            if (board.gameOver()) {
                winner = 1 - turn;
                throw new GameOverException();
            }
            nextTurn();
            return true;
        }
        return false;
    }
}
