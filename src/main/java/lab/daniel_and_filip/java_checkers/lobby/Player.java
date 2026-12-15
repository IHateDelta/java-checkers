package lab.daniel_and_filip.java_checkers.lobby;

import java.io.Serializable;
import java.util.concurrent.atomic.AtomicInteger;

/**
 *
 * @author daniel
 */
public class Player {
    public record PlayerHeader(int id, String Name) implements Serializable{}
    
    private static final AtomicInteger NEXT_ID = new AtomicInteger();
    private final int id = NEXT_ID.getAndIncrement();
    
    private final String name;
    private boolean inGame;
    
    public Player(String _name){
        name = _name;
        inGame = false;
    }
    
    public synchronized PlayerHeader getHeader(){
        return new PlayerHeader(id,name);
    }
    
    public synchronized boolean isInGame(){
        return inGame;
    }
    
    public synchronized void setInGame(boolean status){
        inGame = status;
    }
}
