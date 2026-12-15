package lab.daniel_and_filip.java_checkers.client;

import lab.daniel_and_filip.java_checkers.sockets.SocketHandler;
import lab.daniel_and_filip.java_checkers.sockets.MessageHandler;
import java.io.Serializable;
import lab.daniel_and_filip.java_checkers.communication.MessageType;

/**
 *
 * @author daniel
 */
public abstract class ClientSocketHandler<DataType extends Serializable> implements SocketHandler {
    protected ClientData clientData;
    protected MessageHandler<DataType> messageHandler;
    
    protected ClientSocketHandler(ClientData _clientData){
        clientData = _clientData;
        messageHandler = new MessageHandler<DataType>(getType());
    }

    protected ClientSocketHandler(ClientData _clientData, MessageType _messageType){
        clientData = _clientData;
        messageHandler = new MessageHandler<DataType>(_messageType);
    }

    @Override
    public abstract MessageType getType();
    
}
