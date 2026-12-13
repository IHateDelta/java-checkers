package lab.daniel_and_filip.java_checkers.server;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.io.UncheckedIOException;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicReference;

import lab.daniel_and_filip.java_checkers.communication.Message;
import lab.daniel_and_filip.java_checkers.communication.MessageData;
import lab.daniel_and_filip.java_checkers.communication.MessageType;
import lab.daniel_and_filip.java_checkers.sockets.SocketHandler;
import lab.daniel_and_filip.java_checkers.state.State;

public class ServerClientData {
    private final Socket socket;
    private final ObjectOutputStream out;
    private final AtomicReference<State> state = new AtomicReference<>();
    private volatile int playerId = -1;
    private volatile int roomId = -1;

    public ServerClientData(Socket socket, ObjectOutputStream out){
        this.socket = socket;
        this.out = out;
    }

    public State handle(Message message){
        while(true){
            State currentState = state.get();
            if(currentState == null){
                return null;
            }
            SocketHandler handler = currentState.getHandler(message.getType());
            if(handler == null){
                return null;
            }
            if(state.get() != currentState){
                continue;
            }
            State nextState = handler.handle(message, out, currentState);
            if(state.compareAndSet(currentState, nextState)){
                return nextState;
            }
            return state.get();
        }
    }

    public void send(MessageType messageType, Serializable data){
        Message message = new Message(messageType, new MessageData<>(data));
        synchronized(out){
            try{
                out.writeObject(message);
                out.flush();
                out.reset();
            }catch(IOException e){
                try{
                    socket.close();
                }catch(IOException closeException){
                    e.addSuppressed(closeException);
                }
                throw new UncheckedIOException(e);
            }
        }
    }

    public void close(){
        try{
            socket.close();
        }catch(IOException e){
            System.err.println("Could not close client socket: " + e.getMessage());
        }
    }

    public int getPlayerId(){
        return playerId;
    }

    public void setPlayerId(int playerId){
        this.playerId = playerId;
    }

    public int getRoomId(){
        return roomId;
    }

    public void setRoomId(int roomId){
        this.roomId = roomId;
    }

    public void setState(State state){
        this.state.set(state);
    }

    public State getState(){
        return state.get();
    }
}
