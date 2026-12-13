package lab.daniel_and_filip.java_checkers.client;

import java.io.ObjectOutputStream;
import java.util.ArrayList;

import lab.daniel_and_filip.java_checkers.communication.Message;
import lab.daniel_and_filip.java_checkers.communication.MessageType;
import lab.daniel_and_filip.java_checkers.lobby.Room;
import lab.daniel_and_filip.java_checkers.state.State;

/**
 *
 * @author daniel
 */

public class ClientUpdateLobbyHandler extends ClientSocketHandler<ArrayList<Room.RoomHeader> >{
    public ClientUpdateLobbyHandler(ClientData clientData){
        super(clientData);
    }
    
    public MessageType getType(){
        return MessageType.I_UPDATE_LOBBY;
    }
    
    @Override
    public State handle(
        Message message,
        ObjectOutputStream out,
        State currentState
    ){
        ArrayList<Room.RoomHeader> rooms;
        try{
            rooms = messageHandler.handle(message);
            clientData.rooms = rooms;
            return currentState;
        }catch(Exception e){
            return null;
        }
    }
}
