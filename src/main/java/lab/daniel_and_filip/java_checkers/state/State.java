package lab.daniel_and_filip.java_checkers.state;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Dictionary;
import java.util.Hashtable;

import lab.daniel_and_filip.java_checkers.communication.MessageType;
import lab.daniel_and_filip.java_checkers.communication.Message;
import lab.daniel_and_filip.java_checkers.sockets.SocketHandler;
/**
 *
 * @author daniel
 */
public abstract class State {
    protected Dictionary<MessageType, SocketHandler> socketHandlers;
    
    protected State(){
        socketHandlers = new Hashtable<>();
    }
    
    public final SocketHandler getHandler(MessageType messageType){
        return socketHandlers.get(messageType);
    }
    
    public final State processMessage(Socket socket, ObjectInputStream in, ObjectOutputStream out){
        try{
            Message message = (Message)in.readObject();
            return getHandler(message.getType()).handle(message, out, this);
        }catch(Exception e){
            return null;
        }
    }
}
