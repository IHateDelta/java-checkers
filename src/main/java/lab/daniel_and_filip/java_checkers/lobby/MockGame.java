package lab.daniel_and_filip.java_checkers.lobby;

import java.io.Serializable;
import java.util.Random;

/**
 *
 * @author daniel
 */
public class MockGame implements Serializable {
    int curr_id;
    
    public MockGame(){
        curr_id = 0;
    }
    
    public int getCurrentPlayerId() {
        return curr_id;
    }
    
    public boolean turn(int id, MockMove move) throws Exception{
        if(id==curr_id){
            curr_id = 1 - curr_id;
            if ((new Random()).nextDouble() < 0.1)
                return false;
            else
                return true;
        }else{
            throw new Exception();
        }
        
    }
    
}
