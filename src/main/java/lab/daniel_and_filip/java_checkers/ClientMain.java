package lab.daniel_and_filip.java_checkers;

import java.io.IOException;

import lab.daniel_and_filip.java_checkers.client.ClientData;
import lab.daniel_and_filip.java_checkers.client.ClientWaitingState;
import lab.daniel_and_filip.java_checkers.frontend.MockClientFrontend;
import lab.daniel_and_filip.java_checkers.sockets.SocketStatesLoop;

/**
 *
 * @author daniel
 */
public class ClientMain {
    public static void main(String[] args) throws IOException, ClassNotFoundException {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 4242;

        ClientData clientData = new ClientData(new MockClientFrontend());
        new SocketStatesLoop().run(host, port, new ClientWaitingState(clientData));
    }
}
