package lab.daniel_and_filip.java_checkers.server;

import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.function.Function;

import lab.daniel_and_filip.java_checkers.communication.Message;
import lab.daniel_and_filip.java_checkers.communication.MessageType;
import lab.daniel_and_filip.java_checkers.exceptions.IllegalMessageException;
import lab.daniel_and_filip.java_checkers.sockets.MessageHandler;
import lab.daniel_and_filip.java_checkers.sockets.SocketHandler;
import lab.daniel_and_filip.java_checkers.state.State;

public class ServerSocketHandler<DataType extends Serializable> implements SocketHandler {
    private final MessageType messageType;
    private final MessageHandler<DataType> messageHandler;
    private final Function<DataType, State> action;

    public ServerSocketHandler(MessageType messageType, Function<DataType, State> action){
        this.messageType = messageType;
        this.messageHandler = new MessageHandler<>(messageType);
        this.action = action;
    }

    @Override
    public State handle(Message message, ObjectOutputStream out, State currentState){
        try{
            return action.apply(messageHandler.handle(message));
        }catch(IllegalMessageException e){
            return null;
        }
    }

    @Override
    public MessageType getType(){
        return messageType;
    }
}
