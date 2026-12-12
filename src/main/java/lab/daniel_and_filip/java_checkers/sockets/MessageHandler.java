package lab.daniel_and_filip.java_checkers.sockets;

import java.io.Serializable;

import lab.daniel_and_filip.java_checkers.communication.Message;
import lab.daniel_and_filip.java_checkers.communication.MessageData;
import lab.daniel_and_filip.java_checkers.communication.MessageType;

import lab.daniel_and_filip.java_checkers.exceptions.IllegalMessageException;

/**
 *
 * @author daniel
 */
public class MessageHandler<DataType extends Serializable>{
    //private DataType data;
    private final MessageType messageType;
    private final boolean extractData;
    
    protected MessageHandler(
        MessageType _messageType,
        boolean _extractData
    ){
        messageType = _messageType;
        extractData = _extractData;
    }
    
    public DataType handle(
        Message message
    )throws IllegalMessageException{
        if(message.getType() != messageType){
            throw new IllegalMessageException();
        }
        if(extractData){
            try{
                return (DataType)message.getData().getRawData();
            }catch(Exception e){
                throw new IllegalMessageException();
            }
        }else{
            return null;
        }
    }
    
    //protected abstract MessageType getMessageType();
}
