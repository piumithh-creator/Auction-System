package auction.client;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private TextField serverIPField;

    @FXML
    private Label errorLabel;

    private Stage primaryStage;

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    @FXML
    private void handleJoin() {
        String username = usernameField.getText().trim();
        String ip = serverIPField.getText().trim();

        if (username.isEmpty() || ip.isEmpty()) {
            errorLabel.setText("Please fill all fields.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/auction/client/AuctionView.fxml"));
            Parent root = loader.load();
            AuctionController controller = loader.getController();
            controller.setStage(primaryStage);
            controller.connect(username, ip);

            primaryStage.setTitle("Auction Client - " + username);
            primaryStage.setScene(new Scene(root, 480, 530));
        } catch (Exception e) {
            errorLabel.setText("Failed to load auction view.");
        }
    }
}
