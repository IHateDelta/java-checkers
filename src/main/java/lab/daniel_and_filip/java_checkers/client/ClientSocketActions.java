package lab.daniel_and_filip.java_checkers.client;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.io.UncheckedIOException;

import lab.daniel_and_filip.java_checkers.communication.Message;
import lab.daniel_and_filip.java_checkers.communication.MessageData;
import lab.daniel_and_filip.java_checkers.communication.MessageType;
import lab.daniel_and_filip.java_checkers.frontend.ClientActions;
import  lab.daniel_and_filip.java_checkers.game.Move;

public class ClientSocketActions implements ClientActions {
    private final ObjectOutputStream out;

    public ClientSocketActions(ObjectOutputStream out){
        this.out = out;
    }

    @Override
    public void createGame(){
        send(MessageType.CREATE_GAME, null);
    }

    @Override
    public void joinGame(int roomId){
        send(MessageType.JOIN_GAME, roomId);
    }

    @Override
    public void leaveGame(){
        send(MessageType.LEAVE_GAME, null);
    }

    @Override
    public void startGame(){
        send(MessageType.START_GAME, null);
    }

    @Override
    public void sendMove(Move move){
        send(MessageType.SEND_MOVE, move);
    }

    @Override
    public void disconnect(){
        synchronized(out){
            try{
                out.close();
            }catch(IOException e){
                throw new UncheckedIOException(e);
            }
        }
    }

    private void send(MessageType messageType, Serializable data){
        MessageData<Serializable> messageData = data == null ? null : new MessageData<>(data);
        synchronized(out){
            try{
                out.writeObject(new Message(messageType, messageData));
                out.flush();
                out.reset();
            }catch(IOException e){
                throw new UncheckedIOException(e);
            }
        }
    }
}
