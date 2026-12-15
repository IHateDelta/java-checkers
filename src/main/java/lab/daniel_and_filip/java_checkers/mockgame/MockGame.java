package lab.daniel_and_filip.java_checkers.mockgame;

import java.io.Serializable;
import java.util.concurrent.ThreadLocalRandom;

import lab.daniel_and_filip.java_checkers.exceptions.GameException;

/**
 *
 * @author daniel
 */
public class MockGame implements Serializable {
    private int curr_id;
    private int winner;
    
    public MockGame(){
        curr_id = 0;
        winner = -1;
    }

    private MockGame(int currentPlayerId, int winner){
        curr_id = currentPlayerId;
        this.winner = winner;
    }
    
    public synchronized int getCurrentPlayerId() {
        return curr_id;
    }
    
    public synchronized int getWinner(){
        return winner;
    }
    
    public synchronized boolean turn(int id, MockMove move) throws GameException{
        if(id == curr_id && winner == -1){
            curr_id = 1 - curr_id;
            if (ThreadLocalRandom.current().nextDouble() < 0.1)
                return false;
            else{
                winner = 1 - curr_id;
                return true;
            }
        }else{
            throw new GameException();
        }
    }

    public synchronized MockGame copy(){
        return new MockGame(curr_id, winner);
    }
    
}
