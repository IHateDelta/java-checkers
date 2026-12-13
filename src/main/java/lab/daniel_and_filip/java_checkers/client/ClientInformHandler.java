package lab.daniel_and_filip.java_checkers.client;

import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.function.Consumer;

import lab.daniel_and_filip.java_checkers.communication.Message;
import lab.daniel_and_filip.java_checkers.communication.MessageType;
import lab.daniel_and_filip.java_checkers.exceptions.IllegalMessageException;
import lab.daniel_and_filip.java_checkers.state.State;

public class ClientInformHandler<DataType extends Serializable> extends ClientSocketHandler<DataType> {
    private final MessageType messageType;
    private final Consumer<DataType> receiver;

    public ClientInformHandler(ClientData clientData, MessageType messageType, Consumer<DataType> receiver){
        super(clientData, messageType);
        this.messageType = messageType;
        this.receiver = receiver;
    }

    @Override
    public MessageType getType(){
        return messageType;
    }

    @Override
    public State handle(Message message, ObjectOutputStream out, State currentState){
        try{
            receiver.accept(messageHandler.handle(message));
            return currentState;
        }catch(IllegalMessageException e){
            return null;
        }
    }
}
