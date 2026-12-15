package lab.daniel_and_filip.java_checkers.Board;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import lab.daniel_and_filip.java_checkers.game.Board;
import lab.daniel_and_filip.java_checkers.game.Move;
import org.junit.jupiter.api.Test;

public class BoardTest {

    /** */
    @Test
    public void boardInitTest() {
        Board board = new Board();
        assertNotNull(board.getSquare(0, 0));
        assertNull(board.getSquare(1, 0));
        assertNull(board.getSquare(0, 1));
        assertNotNull(board.getSquare(7, 7));

        assertEquals(0, board.getSquare(0, 0).wTeam());
        assertEquals(1, board.getSquare(7, 7).wTeam());
    }
    /** */
    @Test
    public void moveTest() {
        Board board = new Board();
        Move moveA = new Move(2, 2, 3, 1);
        Move moveB = new Move("B4", "C5");
        assertEquals(1, moveB.getFromColumn());
        assertEquals(3, moveB.getFromRow());
        assertEquals(2, moveB.getToColumn());
        assertEquals(4, moveB.getToRow());

        assertTrue(board.move(0, moveA));
        assertTrue(board.move(0, moveB));

        Move moveC = new Move("B6", "A5");
        assertTrue(board.move(1, moveC));
    }
    /** */
    @Test
    public void takesTest() {
        Board board = new Board();
        board.move(0, new Move("A3", "B4"));
        board.move(0, new Move("B4", "C5"));

        assertNotNull(board.getSquare(4, 2));
        assertNotNull(board.getSquare(5, 1));
        assertNotEquals(board.getSquare(5, 1).wTeam(),
            board.getSquare(4, 2).wTeam());

        assertTrue(board.move(1, new Move("B6", "D4")));
    }
}
