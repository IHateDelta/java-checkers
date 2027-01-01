package lab.daniel_and_filip.java_checkers;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.layout.Pane;

import lab.daniel_and_filip.java_checkers.client.ClientSocketStatesLoop;
import lab.daniel_and_filip.java_checkers.console.ConsoleFrontend;
import lab.daniel_and_filip.java_checkers.gui.GUIFrontend;
import lab.daniel_and_filip.java_checkers.gui.NamePane;

public class GUIMain extends Application {
    private static String host;
    private static int port;
    
    public static void main(String[] args){
        host = args.length > 0 ? args[0] : "localhost";
        port = args.length > 1 ? Integer.parseInt(args[1]) : 4242;
        Application.launch(args);
    }

    
    public void start(Stage stage){
        GUIFrontend frontend = new GUIFrontend(stage);
        Thread netThread = new Thread(() -> {
            try {
                System.out.println("Connecting to server at " + host + ":" + port);
                new ClientSocketStatesLoop().run(host, port, frontend);
            } catch (Exception e) {
                Platform.runLater(e::printStackTrace);
            }
        }, "checkers-client-net");
        netThread.setDaemon(true);
        netThread.start();
    }
}