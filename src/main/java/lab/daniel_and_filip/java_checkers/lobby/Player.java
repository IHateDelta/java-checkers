package lab.daniel_and_filip.java_checkers.lobby;

/**
 *
 * @author daniel
 */
public class Player {
    private String name;
    private boolean inGame;
    
    public Player(String _name, boolean _inGame){
        name = _name;
        inGame = inGame;
    }
    
    public String getName(){
        return name;
    }
    
    public boolean isInGame(){
        return inGame;
    }
    
    public void setInGame(boolean status){
        inGame = status;
    }
}
