package lab.daniel_and_filip.java_checkers.lobby;

/**
 *
 * @author daniel
 */
public class Player {
    public record PlayerHeader(int id, String Name){}
    
    private static int nextId = 0;
    private final int id;
    
    private final String name;
    private boolean inGame;
    
    public Player(String _name, boolean _inGame){
        synchronized(this){
            id = nextId;
            nextId++;
            name = _name;
            inGame = inGame;
        }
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
