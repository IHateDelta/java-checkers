package lab.daniel_and_filip.java_checkers.game;

import java.io.Serializable;

public class MoveValidator implements Serializable {

    /**.
     * validates the move from to given coordinates on a given board
     * @param board
     * @param playerId
     * @param fromRow
     * @param fromColumn
     * @param toRow
     * @param toColumn
     * @return is move legal or not
     */
    public synchronized Boolean validateMove(final Board board,
        final int playerId,
        final int fromRow, final int fromColumn,
        final int toRow, final int toColumn) {
        if (fromRow < 0 || fromRow > 8) { return false; }
        if (fromColumn < 0 || fromColumn > 8) { return false; }
        if (toRow < 0 || toRow > 8) { return false; }
        if (toColumn < 0 || toColumn > 8) { return false; }
        if (board.getSquare(fromRow, fromColumn) == null
                || board.getSquare(toRow, toColumn) != null) {
            return false; // rusza sie czyms i idzie na wolne pole
        }
        if (board.getSquare(fromRow, fromColumn).wTeam() != playerId) {
            return  false; // check ownership
        }
        if (Math.abs(fromRow - toRow) == 1
                && Math.abs(fromColumn - toColumn) == 1) { //ruch o jedna kratke
            if (board.getSquare(fromRow, fromColumn).wTeam() == 0) {
                if (fromRow - toRow < 0) { // gracz z dolu idzie do gory
                    return true;
                }
            } else if (board.getSquare(fromRow, fromColumn).wTeam() == 1) {
                if (fromRow - toRow > 0) { // gracz z gory idzie na dol
                    return true;
                }
            }
        } else if (Math.abs(fromRow - toRow) == 2
            && Math.abs(fromColumn - toColumn) == 2) { //ruch o 2 kratki (bicie)
            if (board.getSquare((toRow + fromRow) / 2,
                    (toColumn + fromColumn) / 2).wTeam()
                    == board.getSquare(fromRow, fromColumn).wTeam()) {
                return false; // nie przeskakujemy nad wlasnymi pionkami
            }
            if (board.take((toRow + fromRow) / 2,
                    (toColumn + fromColumn) / 2)) {
                return true;
            }
        }
        return false;
    }

    /**alias for validateMove(Board, int, int, int, int).
     * @param board
     * @param playerId
     * @param move
     * @return is move legal
     */
    public Boolean validateMove(final Board board,
        final int playerId, final Move move) {
        return validateMove(board, playerId,
            move.getFromRow(), move.getFromColumn(),
            move.getToRow(), move.getToColumn());
    }

}
