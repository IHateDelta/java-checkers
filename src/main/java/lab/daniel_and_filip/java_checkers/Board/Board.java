package lab.daniel_and_filip.java_checkers.Board;


public class Board {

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
    // Piece[] pieces = new Piece[24];
    /**  */
    public Board() {
        int team = 0;
        for (int i = 0; i < boardSize; i++) {
            if (i > 3) { team = 1; }
            if (i > 2 && i < 5) { continue; }
            for (int j = 0; j < 8; j += 2) {
                if (j == 0 && i % 2 == 1) {
                    j++;
                }
                Piece piece = new Piece(team);
                board[i][j] = piece;
            }
        }
    }

    /**
     * @param row
     * @param column
     * @return piece sitting on a square with given row and column coordinates
     */
    public Piece getSquare(final int row, final int column) {
        return board[row][column];
    }

    protected void addPiece(final int row, final int column, int team) {
        board[row][column] = new Piece(team);
    }
    protected void removePiece(final int row, final int column) {
        board[row][column] = null;
    }

    /**
     *
     * @param fromRow
     * @param fromColumn
     * @param toRow
     * @param toColumn
     * @return was moving succesful
     */
    public Boolean move(final int fromRow, final int fromColumn,
        final int toRow, final int toColumn) {
        if (validator.validateMove(
                this, fromRow, fromColumn, toRow, toColumn)) {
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
    public Boolean move(final Move aMove) {
        if (move(aMove.getFromRow(), aMove.getFromColumn(),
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
    public Boolean take(final int fromRow, final int fromColumn) {
        if (board[fromRow][fromColumn] == null) {
            return false;
        }
        board[fromRow][fromColumn] = null;
        return true;
    }

}
