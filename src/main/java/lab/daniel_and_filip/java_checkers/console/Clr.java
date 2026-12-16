package lab.daniel_and_filip.java_checkers.console;

/**
 *
 * @author daniel
 */
public enum Clr {
    R("\033[0m"),
    CW("\033[97;41m"),
    CB("\033[30;41m"),
    FD("\033[31;41m"),
    FL("\033[33;43m"),
    L1("\033[97;44m"),
    L2("\033[97;42m"),
    CM("\033[97;48:5:26m"),
    PR("\033[93m"),
    HD("\033[97;48:5:202m");
    private String ansiCode;
    
    private Clr(String _ansiCode){
        ansiCode = _ansiCode;
    }
    
    public String a(){
        return ansiCode;
    }
    
}
