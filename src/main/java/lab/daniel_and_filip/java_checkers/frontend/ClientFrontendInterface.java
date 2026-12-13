package lab.daniel_and_filip.java_checkers.frontend;

import java.util.Optional;

import lab.daniel_and_filip.java_checkers.communication.Message;
import lab.daniel_and_filip.java_checkers.communication.MessageType;
import lab.daniel_and_filip.java_checkers.lobby.MockMove;

public interface ClientFrontendInterface {
    String getName();

    //LobbyAction getLobbyAction();

    MockMove getMove();

    //to be continued
}
