package lab.daniel_and_filip.java_checkers.sockets;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Objects;

import lab.daniel_and_filip.java_checkers.state.State;

public class SocketStatesLoop {

    public void run(String host, int port, State initialState)
        throws IOException, ClassNotFoundException {
        Objects.requireNonNull(initialState, "initialHandler");
        try (Socket socket = new Socket(host, port);
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream())) {
            out.flush();
            try (ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {
                State currentState = initialState;
                while (currentState != null && !socket.isClosed()) {
                    currentState = currentState.processMessage(socket,in,out);
                }
            }
        }
    }
}
