package lab.daniel_and_filip.java_checkers.Board;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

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

}
