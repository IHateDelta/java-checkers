package lab.daniel_and_filip.java_checkers.client;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

import lab.daniel_and_filip.java_checkers.communication.Message;
import lab.daniel_and_filip.java_checkers.communication.MessageType;
import lab.daniel_and_filip.java_checkers.lobby.Player;
import lab.daniel_and_filip.java_checkers.state.State;

/**
 *
 * @author daniel
 */
/*
public abstract class ClientUpdateLobbyHandler extends ClientSocketHandler<List<Player.PlayerHeader> >{
    private State successState;
    private State failureState;
    public ClientUpdateLobbyHandler(ClientData clientData, State _successState, State _failureState){
        super(clientData);
        successState = _successState;
        failureState = _failureState;
    }
    
    @Override
    public State handle(
        Message message,
        ObjectOutputStream out,
        State currentState
    ){
        Message msg;
        boolean isSuccessful;
        try{
            msg = (Message)in.readObject();
            isSuccessful = messageHandler.handle(msg);
            if(isSuccessful){
                return successState;
            }else{
                return failureState;
            }
        }catch(Exception e){
            return null;
        }
    }
    
    
    
    
}
*/