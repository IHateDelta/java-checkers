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
public class ClientConnectReceiveHandler implements SocketHandler {
    MessageHandler<Boolean> messageHandler;
    public ClientConnectReceiveHandler(){
        messageHandler = new MessageHandler(MessageType.R_CONNECT,true);
    }
    
    @Override
    public SocketHandler handle(
        Socket socket,
        ObjectInputStream in,
        ObjectOutputStream out
    ){
        Message msg;
        boolean isSuccessful;
        try{
            msg = (Message)in.readObject();
            isSuccessful = messageHandler.handle(msg);
            if(isSuccessful){
                return this;
            }else{
                return new ClientErrorHandler();
            }
        }catch(Exception e){
            return new ClientErrorHandler();
        }
    }
    
}
