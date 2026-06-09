module auction {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.base;

    opens auction.server to javafx.fxml;
    opens auction.client to javafx.fxml;

    exports auction.server;
    exports auction.client;
    exports auction.handler;
}
