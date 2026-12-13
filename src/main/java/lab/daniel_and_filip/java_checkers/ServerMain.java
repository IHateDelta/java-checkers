package lab.daniel_and_filip.java_checkers;

import java.io.IOException;
import lab.daniel_and_filip.java_checkers.server.ServerData;
import lab.daniel_and_filip.java_checkers.server.ServerSocketStatesLoop;

public class ServerMain {
    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 4242;
        ServerData serverData = new ServerData();
        new ServerSocketStatesLoop().run(port, serverData);
    }
}
