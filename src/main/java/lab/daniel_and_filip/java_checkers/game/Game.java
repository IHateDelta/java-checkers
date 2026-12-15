package lab.daniel_and_filip.java_checkers.game;

import java.io.Serializable;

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

    //private constructor for cloning
    private Game(final Board board, final int[] players, final int turn, final int turnCounter, final int winner){
        this.board = new Board(board);
        this.players = players;
        this.turn = turn;
        this.turnCounter = turnCounter;
        this.winner = winner;
    }

    public Game(Game other) {
        this(other.board,other.players,other.turn,other.turnCounter,other.winner);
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
        if (board.move(playerId, move) && winner != -1) {
            if (board.gameOver()) {
                winner = 1 - turn;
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
