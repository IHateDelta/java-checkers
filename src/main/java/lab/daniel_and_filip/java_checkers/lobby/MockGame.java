package lab.daniel_and_filip.java_checkers.lobby;

import java.io.Serializable;
import java.util.Random;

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
    
    public int getCurrentPlayerId() {
        return curr_id;
    }
    
    public int getWinner(){
        return winner;
    }
    
    public boolean turn(int id, MockMove move) throws GameException{
        if(id==curr_id || winner != -1){
            curr_id = 1 - curr_id;
            if ((new Random()).nextDouble() < 0.1)
                return false;
            else{
                winner = 1 - curr_id;
                return true;
            }
        }else{
            throw new GameException();
        }
    }
    
}
