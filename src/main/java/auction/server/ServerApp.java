package auction.server;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ServerApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/auction/server/ServerView.fxml"));
        Parent root = loader.load();
        primaryStage.setTitle("Auction Server");
        primaryStage.setScene(new Scene(root, 600, 520));
        primaryStage.setOnCloseRequest(e -> {
            if (Server.auctionActive) {
                Server.endAuction();
            }
        });
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
