package lab.daniel_and_filip.java_checkers.game;

import java.io.Serializable;

public class Move implements Serializable {

    final private int fromRow;
    final private int fromColumn;
    final private int toRow;
    final private int toColumn;

    /**
     *
     * @param fRow
     * @param fColumn
     * @param tRow
     * @param tCoulmn
     */
    public Move(final int fRow, final int fColumn,
        final int tRow, final int tCoulmn) {
            this.fromRow = fRow;
            this.fromColumn = fColumn;
            this.toRow = tRow;
            this.toColumn = tCoulmn;
        }

    /**
     *
     * @param fromCords
     * @param toCords
     */
    public Move(final String fromCords, final String toCords) {
        char[] a;
        String t;
        t = fromCords.toLowerCase();
        a = t.toCharArray();
        fromColumn = a[0] - 'a';
        fromRow = a[1] - '1';
        t = toCords.toLowerCase();
        a = t.toCharArray();
        toColumn = a[0] - 'a';
        toRow = a[1] - '1';
    }

    /**
     * @return this.fromRow
     */
    public int getFromRow() {
        return fromRow;
    }
    /**
     * @return this.fromColumn
     */
    public int getFromColumn() {
        return fromColumn;
    }
    /**
     * @return this.toRow
     */
    public int getToRow() {
        return toRow;
    }
    /**
     * @return this.toColumn
     */
    public int getToColumn() {
        return toColumn;
    }
}
