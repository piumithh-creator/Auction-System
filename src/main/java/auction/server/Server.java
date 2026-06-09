package auction.server;

import auction.handler.ClientHandler;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class Server {

    public static final int PORT = 6000;
    public static String itemName = "Vintage Watch";
    public static double startingPrice = 5000.0;

    public static double currentHighestBid = startingPrice;
    public static String currentHighestBidder = "None";
    public static boolean auctionActive = false;

    public static final List<ClientHandler> clients = new ArrayList<>();

    private static ServerSocket serverSocket;
    private static Consumer<String> logCallback;

    public static void setLogCallback(Consumer<String> callback) {
        logCallback = callback;
    }

    public static void log(String message) {
        if (logCallback != null) {
            logCallback.accept(message);
        }
    }

    public static void startServer() {
        auctionActive = true;
        currentHighestBid = startingPrice;
        currentHighestBidder = "None";

        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(PORT);
                log("Server started on port " + PORT);
                log("Item: " + itemName + " | Starting Price: " + startingPrice);
                while (auctionActive) {
                    try {
                        Socket clientSocket = serverSocket.accept();
                        ClientHandler handler = new ClientHandler(clientSocket);
                        synchronized (clients) {
                            clients.add(handler);
                        }
                        new Thread(handler).start();
                    } catch (IOException e) {
                        if (!auctionActive) break;
                    }
                }
            } catch (IOException e) {
                if (auctionActive) {
                    log("Server error: " + e.getMessage());
                }
            }
        }).start();
    }

    public static synchronized void endAuction() {
        auctionActive = false;
        String message;
        if (currentHighestBidder.equals("None")) {
            message = "AUCTION_END:None:0";
            log("Auction ended. No bids were placed.");
        } else {
            message = "AUCTION_END:" + currentHighestBidder + ":" + currentHighestBid;
            log("Auction ended. Winner: " + currentHighestBidder + " with bid: " + currentHighestBid);
        }
        broadcast(message);
        synchronized (clients) {
            for (ClientHandler c : clients) {
                c.close();
            }
            clients.clear();
        }
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException ignored) {}
    }

    public static void broadcast(String message) {
        synchronized (clients) {
            for (ClientHandler c : clients) {
                c.send(message);
            }
        }
    }

    public static void removeClient(ClientHandler handler) {
        synchronized (clients) {
            clients.remove(handler);
        }
    }
}
