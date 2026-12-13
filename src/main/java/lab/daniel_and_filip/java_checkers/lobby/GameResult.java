package lab.daniel_and_filip.java_checkers.lobby;

import org.javatuples.Pair;
import java.util.List;

/**
 *
 * @author daniel
 */
public record GameResult(List<Pair<Player.PlayerHeader,GameOutcome> > PlayerResults){}
