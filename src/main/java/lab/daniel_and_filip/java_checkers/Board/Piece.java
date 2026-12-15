package lab.daniel_and_filip.java_checkers.Board;

public class Piece {
    /** */
    private int team;
    /**
     * @param _team
     */
    public Piece(final int _team) {

        this.team = _team;
    }

    /**.
     * what team
     * @return this piece's team id
     */
    public int wTeam() {
        return team;
    }
}
