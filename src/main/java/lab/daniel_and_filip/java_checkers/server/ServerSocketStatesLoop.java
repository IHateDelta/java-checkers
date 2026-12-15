package lab.daniel_and_filip.java_checkers.server;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import lab.daniel_and_filip.java_checkers.communication.Message;

public class ServerSocketStatesLoop {
    private static final int MAX_CLIENT_CONNECTIONS = 64;

    public void run(int port, ServerData serverData) throws IOException {
        Set<Socket> activeSockets = ConcurrentHashMap.newKeySet();
        AtomicInteger threadNumber = new AtomicInteger();
        ThreadPoolExecutor workers = new ThreadPoolExecutor(
            0,
            MAX_CLIENT_CONNECTIONS,
            60L,
            TimeUnit.SECONDS,
            new SynchronousQueue<>(),
            task -> new Thread(task, "checkers-client-" + threadNumber.incrementAndGet())
        );
        try(ServerSocket serverSocket = new ServerSocket(port)){
            while(true){
                Socket socket = serverSocket.accept();
                activeSockets.add(socket);
                try{
                    workers.execute(() -> {
                        try{
                            serve(socket, serverData);
                        }finally{
                            activeSockets.remove(socket);
                        }
                    });
                }catch(RejectedExecutionException e){
                    activeSockets.remove(socket);
                    try{
                        socket.close();
                    }catch(IOException closeException){
                        e.addSuppressed(closeException);
                    }
                    System.err.println("Rejected client connection: connection limit reached");
                }
            }
        }finally{
            for(Socket socket : activeSockets){
                try{
                    socket.close();
                }catch(IOException e){
                    System.err.println("Could not close client socket: " + e.getMessage());
                }
            }
            workers.shutdownNow();
        }
    }

    private void serve(Socket socket, ServerData serverData){
        ServerClientData client = null;
        try(socket;
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream())){
            out.flush();
            try(ObjectInputStream in = new ObjectInputStream(socket.getInputStream())){
                client = new ServerClientData(socket, out);
                client.setState(new ServerStartingState(serverData, client));
                while(!socket.isClosed()){
                    Message message = (Message)in.readObject();
                    if(serverData.handleMessage(client, message) == null){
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
