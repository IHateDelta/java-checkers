package lab.daniel_and_filip.java_checkers.client;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import lab.daniel_and_filip.java_checkers.communication.Message;
import lab.daniel_and_filip.java_checkers.communication.MessageType;
import lab.daniel_and_filip.java_checkers.state.State;

/**
 *
 * @author daniel
 */
public abstract class ClientBooleanHandler extends ClientSocketHandler<Boolean>{
    private State successState;
    private State failureState;
    public ClientBooleanHandler(ClientData clientData, State _successState, State _failureState){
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
        boolean isSuccessful;
        try{
            isSuccessful = messageHandler.handle(message);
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
