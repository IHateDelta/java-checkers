package lab.daniel_and_filip.java_checkers.sockets;

import java.net.Socket;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 *
 * @author daniel
 */
public interface SocketHandler{
    public SocketHandler handle(
        Socket socket,
        ObjectInputStream in,
        ObjectOutputStream out
    );
}