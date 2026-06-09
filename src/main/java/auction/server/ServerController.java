package auction.server;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class ServerController {

    @FXML
    private TextField itemNameField;

    @FXML
    private TextField startingPriceField;

    @FXML
    private Button startButton;

    @FXML
    private Button endButton;

    @FXML
    private Label statusLabel;

    @FXML
    private Label highestBidLabel;

    @FXML
    private Label highestBidderLabel;

    @FXML
    private TextArea logArea;

    @FXML
    public void initialize() {
        itemNameField.setText(Server.itemName);
        startingPriceField.setText(String.valueOf(Server.startingPrice));
        endButton.setDisable(true);
        statusLabel.setText("Status: Not Started");
        highestBidLabel.setText("Highest Bid: —");
        highestBidderLabel.setText("Highest Bidder: —");

        Server.setLogCallback(msg -> Platform.runLater(() -> {
            logArea.appendText(msg + "\n");
            updateBidInfo();
        }));
    }

    @FXML
    private void handleStart() {
        String name = itemNameField.getText().trim();
        String priceText = startingPriceField.getText().trim();

        if (name.isEmpty()) {
            appendLog("Item name cannot be empty.");
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceText);
            if (price <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            appendLog("Invalid starting price.");
            return;
        }

        Server.itemName = name;
        Server.startingPrice = price;

        itemNameField.setDisable(true);
        startingPriceField.setDisable(true);
        startButton.setDisable(true);
        endButton.setDisable(false);
        statusLabel.setText("Status: LIVE");

        Server.startServer();
        updateBidInfo();
    }

    @FXML
    private void handleEnd() {
        Server.endAuction();
        endButton.setDisable(true);
        statusLabel.setText("Status: Ended");
        updateBidInfo();
    }

    private void updateBidInfo() {
        String bidder = Server.currentHighestBidder;
        double bid = Server.currentHighestBid;
        if (bidder.equals("None")) {
            highestBidLabel.setText("Highest Bid: —");
            highestBidderLabel.setText("Highest Bidder: —");
        } else {
            highestBidLabel.setText("Highest Bid: " + bid);
            highestBidderLabel.setText("Highest Bidder: " + bidder);
        }
    }

    private void appendLog(String msg) {
        Platform.runLater(() -> logArea.appendText(msg + "\n"));
    }
}
