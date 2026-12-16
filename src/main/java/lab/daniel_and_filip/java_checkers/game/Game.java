package lab.daniel_and_filip.java_checkers.game;

import java.io.Serializable;
import java.util.Arrays;

import lab.daniel_and_filip.java_checkers.exceptions.GameException;

public class Game implements Serializable {

    private Board board;
    private int[] players = new int[2];
    private int turn = 0;
    private int turnCounter = 0;
    private int winner = -1;

    public Game() {
        board = new Board();
    }

    public Game(final int playerId1, final int playerId2) {
        board = new Board(playerId1, playerId2);
        players[0] = playerId1;
        players[1] = playerId2;
    }

    public Game(Game other) {
        synchronized(other){
            this.board = new Board(other.board);
            this.players = Arrays.copyOf(other.players, other.players.length);
            this.turn = other.turn;
            this.turnCounter = other.turnCounter;
            this.winner = other.winner;
        }
    }

    public synchronized Board getBoard() {
        return new Board(board);
    }
    
    public synchronized int[] getPlayerIds(){
        int[] playerIds = {players[0],players[1]};
        return playerIds;
    }

    private void nextTurn() {
        turn = 1 - turn;
        turnCounter++;
    }
    
    public synchronized int getCurrentPlayerId() {
        return players[turn];
    }
    public synchronized int getWinner() {
        return players[winner];
    }

    /**
     *
     * @param playerId
     * @param move
     * @return was moving succesful
     */
    public synchronized Boolean makeAMove(final int playerId, final Move move)
            throws GameException {
        if (winner == -1 && playerId == players[turn] && board.move(playerId, move)) {
            if (board.gameOver()) {
                winner = turn;
                return true;
            }else{
                nextTurn();
                return false;
            }
            
        }else{
            throw new GameException();
        }
    }
}
