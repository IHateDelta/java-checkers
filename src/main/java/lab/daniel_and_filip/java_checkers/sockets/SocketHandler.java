package lab.daniel_and_filip.java_checkers.sockets;

import java.net.Socket;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import lab.daniel_and_filip.java_checkers.state.State;
import lab.daniel_and_filip.java_checkers.communication.MessageType;
import lab.daniel_and_filip.java_checkers.communication.Message;

/**
 *
 * @author daniel
 */
public interface SocketHandler{
    public State handle(
        Message message,
        ObjectOutputStream out,
        State currentState
    );
    
    public MessageType getType();
}