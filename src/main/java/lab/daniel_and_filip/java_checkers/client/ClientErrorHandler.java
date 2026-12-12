package lab.daniel_and_filip.java_checkers.client;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import lab.daniel_and_filip.java_checkers.sockets.SocketHandler;
import lab.daniel_and_filip.java_checkers.sockets.MessageHandler;
import lab.daniel_and_filip.java_checkers.communication.Message;
import lab.daniel_and_filip.java_checkers.communication.MessageType;

/**
 *
 * @author daniel
 */
public class ClientErrorHandler implements SocketHandler {
    public ClientErrorHandler(){
    }
    
    @Override
    public SocketHandler handle(
        Socket socket,
        ObjectInputStream in,
        ObjectOutputStream out
    ){
        System.exit(1);
        return null;
    }
    
}
