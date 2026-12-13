package lab.daniel_and_filip.java_checkers.client;

import java.util.ArrayList;

import lab.daniel_and_filip.java_checkers.lobby.MockGame;
import lab.daniel_and_filip.java_checkers.lobby.Room;

/**
 *
 * @author daniel
 */
public class ClientData {
    public int playerId;
    public int gameId;
    public MockGame game;
    public ArrayList<Room.RoomHeader> rooms;
}
