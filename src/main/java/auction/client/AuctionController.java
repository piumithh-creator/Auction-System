package auction.client;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class AuctionController {

    @FXML
    private Label itemLabel;

    @FXML
    private Label startingPriceLabel;

    @FXML
    private Label highestBidLabel;

    @FXML
    private TextArea historyArea;

    @FXML
    private TextField bidField;

    @FXML
    private Button placeBidBtn;

    @FXML
    private Button disconnectBtn;

    private Stage stage;
    private Socket socket;
    private PrintWriter out;
    private String username;

    public void setStage(Stage stage) {
        this.stage = stage;
        stage.setOnCloseRequest(e -> disconnect());
    }

    public void connect(String username, String ip) {
        this.username = username;
        new Thread(() -> {
            try {
                socket = new Socket(ip, 6000);
                out = new PrintWriter(socket.getOutputStream(), true);
                out.println("JOIN:" + username);

                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                String line;
                while ((line = in.readLine()) != null) {
                    final String msg = line;
                    Platform.runLater(() -> handleServerMessage(msg));
                }
            } catch (IOException e) {
                Platform.runLater(() -> appendHistory("Disconnected from server."));
            }
        }).start();
    }

    private void handleServerMessage(String message) {
        if (message.startsWith("INFO:")) {
            String[] parts = message.split(":", 3);
            if (parts.length >= 3) {
                itemLabel.setText("Item: " + parts[1]);
                startingPriceLabel.setText("Starting Price: " + parts[2]);
                highestBidLabel.setText("Highest Bid: " + parts[2] + " (Starting)");
            }

        } else if (message.startsWith("UPDATE:")) {
            String[] parts = message.split(":", 3);
            if (parts.length >= 3) {
                String bidder = parts[1];
                String amount = parts[2];
                highestBidLabel.setText("Highest Bid: " + amount + " by " + bidder);
                appendHistory("New highest bid: " + amount + " by " + bidder);
            }

        } else if (message.startsWith("REJECTED:")) {
            appendHistory("Bid rejected: " + message.substring(9));

        } else if (message.startsWith("AUCTION_END:")) {
            String[] parts = message.split(":", 3);
            if (parts.length >= 3) {
                String winner = parts[1];
                String amount = parts[2];
                String endMsg = winner.equals("None")
                        ? "Auction ended. No bids were placed."
                        : "Auction ended! Winner: " + winner + " with bid: " + amount;

                appendHistory(endMsg);
                placeBidBtn.setDisable(true);
                bidField.setDisable(true);

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Auction Ended");
                alert.setHeaderText(null);
                alert.setContentText(endMsg);
                alert.showAndWait();
            }
        }
    }

    @FXML
    private void handlePlaceBid() {
        String text = bidField.getText().trim();
        if (text.isEmpty()) return;
        try {
            Double.parseDouble(text);
            if (out != null) {
                out.println("BID:" + text);
            }
            bidField.clear();
        } catch (NumberFormatException e) {
            appendHistory("Invalid amount: " + text);
        }
    }

    @FXML
    private void handleDisconnect() {
        disconnect();
    }

    private void disconnect() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException ignored) {}
        Platform.exit();
    }

    private void appendHistory(String msg) {
        historyArea.appendText(msg + "\n");
    }
}
