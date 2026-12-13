package lab.daniel_and_filip.java_checkers.client;

import java.util.ArrayList;

import lab.daniel_and_filip.java_checkers.communication.MessageType;
import lab.daniel_and_filip.java_checkers.lobby.Room;

/**
 *
 * @author daniel
 */

public class ClientUpdateLobbyHandler extends ClientInformHandler<ArrayList<Room.RoomHeader>>{
    public ClientUpdateLobbyHandler(ClientData clientData){
        super(clientData, MessageType.I_UPDATE_LOBBY, clientData::updateLobby);
    }
}
