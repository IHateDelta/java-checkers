package lab.daniel_and_filip.java_checkers.communication;

import java.io.Serializable;


/**
 *
 * @author daniel
 */
public class Message implements Serializable{
    protected MessageType messageType;
    protected MessageData messageData;
    
    public Message(
        MessageType _messageType,
        MessageData _messageData
    ){
        messageType = _messageType;
        messageData = _messageData;
    }
    
    public MessageType getType(){
        return messageType;
    }
    
    public MessageData getData(){
        return messageData;
    }
    
}
