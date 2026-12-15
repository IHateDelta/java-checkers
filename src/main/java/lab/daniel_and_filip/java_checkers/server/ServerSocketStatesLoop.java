package lab.daniel_and_filip.java_checkers.server;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

import lab.daniel_and_filip.java_checkers.communication.Message;

public class ServerSocketStatesLoop {
    public void run(int port, ServerData serverData) throws IOException {
        try(ServerSocket serverSocket = new ServerSocket(port)){
            while(true){
                Socket socket = serverSocket.accept();
                new Thread(() -> serve(socket, serverData), "checkers-client-" + socket.getPort()).start();
            }
        }
    }

    private void serve(Socket socket, ServerData serverData){
        ServerClientData client = null;
        try(socket;
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream()))
            {
            out.flush();
            try(ObjectInputStream in = new ObjectInputStream(socket.getInputStream())){
                client = new ServerClientData(socket, out);
                client.setState(new ServerStartingState(serverData, client));
                while(!socket.isClosed()){
                    Message message = (Message)in.readObject();
                    if(client.handle(message) == null){
                        break;
                    }
                }
            }
        }catch(EOFException e){
            // A client closing its connection is normal.
        }catch(IOException | ClassNotFoundException e){
            System.err.println("Client connection ended: " + e.getMessage());
        }catch(RuntimeException e){
            System.err.println("Client connection failed: " + e.getMessage());
        }finally{
            if(client != null){
                serverData.disconnect(client);
            }
        }
    }
}
