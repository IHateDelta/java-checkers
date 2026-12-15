package lab.daniel_and_filip.java_checkers.game;

import java.io.Serializable;
import java.util.Arrays;

public class Board implements Serializable {

// 7| | | | | | | | |
// 6| | | | | | | | |
// 5| | | | | | | | |
// 4| | | | | | | | |
// 3| | | | | | | | |
// 2| | | | | | | | |
// 1| | | | | | | | |
// 0| | | | | | | | |
//  -----------------
//   0 1 2 3 4 5 6 7

    /**  */
    private int boardSize = 8;
    /** current state of the board. */
    private Piece[][] board = new Piece[boardSize][boardSize];
    /** move validator.*/
    private MoveValidator validator = new MoveValidator();
    /** players' ids */
    private int[] players = new int[2];
    private int[] piecesCounter = new int[2];

    // Piece[] pieces = new Piece[24];
    /**  */
    public Board() {
        boardInit(0, 1);
        players[0] = 0;
        players[1] = 1;
    }
    public Board(int player1, int player2) {
        boardInit(player1, player2);
        players[0] = player1;
        players[1] = player2;
    }

    //copy constructor
    public Board(Board other) {
        synchronized(other){
            this.boardSize = other.boardSize;
            this.board = new Piece[boardSize][];
            for(int row = 0; row < boardSize; row++){
                this.board[row] = Arrays.copyOf(other.board[row], other.board[row].length);
            }
            this.validator = other.validator;
            this.players = Arrays.copyOf(other.players, other.players.length);
            this.piecesCounter = Arrays.copyOf(other.piecesCounter, other.piecesCounter.length);
        }
    }

    private void boardInit(int player1, int player2) {
        int team = player1;
        for (int i = 0; i < boardSize; i++) {
            if (i > 3) { team = player2; }
            if (i > 2 && i < 5) { continue; }
            for (int j = 0; j < 8; j += 2) {
                if (j == 0 && i % 2 == 1) {
                    j++;
                }
                Piece piece = new Piece(team);
                board[i][j] = piece;
                if (team == player1){
                    piecesCounter[0]++;
                } else {
                    piecesCounter[1]++;
                }
            }
        }
    }
    /**
     * @param row
     * @param column
     * @return piece sitting on a square with given row and column coordinates
     */
    public synchronized Piece getSquare(final int row, final int column) {
        return board[row][column];
    }


    /**
     *
     * @param fromRow
     * @param fromColumn
     * @param toRow
     * @param toColumn
     * @return was moving succesful
     */
    public synchronized Boolean move(final int playerId,
            final int fromRow, final int fromColumn,
            final int toRow, final int toColumn) {
        if (validator.validateMove(
                this, playerId, fromRow, fromColumn, toRow, toColumn)) {
            board[toRow][toColumn] = board[fromRow][fromColumn];
            board[fromRow][fromColumn] = null;
            return true;
        }
        return false;
    }

    /**
     *
     * @param aMove
     * @return was moving succesful
     */
    public Boolean move(final int playerId, final Move aMove) {
        if (move(playerId, aMove.getFromRow(), aMove.getFromColumn(),
                aMove.getToRow(), aMove.getToColumn())) {
            return true;
        }
        return false;
    }

    /**
     *
     * @param fromRow
     * @param fromColumn
     * @return was takin succesful
     */
    public synchronized Boolean take(final int fromRow, final int fromColumn) {
        if (board[fromRow][fromColumn] == null) {
            return false;
        }
        if (board[fromRow][fromColumn].wTeam() == players[0]) {
            piecesCounter[0]--;
        } else {
            piecesCounter[1]--;
        }
        board[fromRow][fromColumn] = null;
        return true;
    }

    /**checks if either side ran out of pieces
     * @return is game over
     */
    public synchronized Boolean gameOver() {
        if (piecesCounter[0] == 0 || piecesCounter[1] == 0) {
            return true;
        }
        return false;
    }

    public synchronized Piece[][] getPieces() {
        Piece[][] copy = new Piece[boardSize][];
        for(int row = 0; row < boardSize; row++){
            copy[row] = Arrays.copyOf(board[row], board[row].length);
        }
        return copy;
    }

}
