package lab.daniel_and_filip.java_checkers.client;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import lab.daniel_and_filip.java_checkers.communication.Message;
import lab.daniel_and_filip.java_checkers.communication.MessageData;
import lab.daniel_and_filip.java_checkers.communication.MessageType;
import lab.daniel_and_filip.java_checkers.frontend.ClientFrontendInterface;
import lab.daniel_and_filip.java_checkers.state.State;

public class ClientSocketStatesLoop {
    public void run(String host, int port, ClientFrontendInterface frontend)
        throws IOException, ClassNotFoundException {
        ClientData clientData = new ClientData(frontend);
        try (Socket socket = new Socket(host, port);
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream())) {
            out.flush();
            try (ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {
                out.writeObject(new Message(MessageType.SET_NAME, new MessageData<>(frontend.getName())));
                out.flush();
                out.reset();
                frontend.onClientReady(new ClientSocketActions(out), clientData);

                State currentState = new ClientWaitingState(clientData);
                while (currentState != null && !socket.isClosed()) {
                    currentState = currentState.processMessage(socket, in, out);
                }
            }
        }
    }
}
