package lab.daniel_and_filip.java_checkers.sockets;

import java.io.Serializable;

import lab.daniel_and_filip.java_checkers.communication.Message;
import lab.daniel_and_filip.java_checkers.communication.MessageType;
import lab.daniel_and_filip.java_checkers.communication.MessageRequest;

import lab.daniel_and_filip.java_checkers.exceptions.IllegalMessageException;

/**
 *
 * @author daniel
 */
public class MessageHandler<DataType extends Serializable>{
    private final MessageType messageType;
    
    public MessageHandler(
        MessageType _messageType
    ){
        messageType = _messageType;
    }
    
    public DataType handle(
        Message message
    )throws IllegalMessageException{
        if(message.getType() != messageType){
            throw new IllegalMessageException();
        }
        if(messageType.getRequest() != MessageRequest.SEND_BLANK){
            try{
                return (DataType)message.getData().getRawData();
            }catch(Exception e){
                throw new IllegalMessageException();
            }
        }else{
            return null;
        }
    }
}
