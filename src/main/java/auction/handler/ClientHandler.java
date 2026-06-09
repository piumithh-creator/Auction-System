package auction.handler;

import auction.server.Server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private PrintWriter out;
    private String username = "Unknown";

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            out = new PrintWriter(socket.getOutputStream(), true);
            send("INFO:" + Server.itemName + ":" + Server.startingPrice);

            String line;
            while ((line = in.readLine()) != null) {
                if (!Server.auctionActive) break;

                if (line.startsWith("JOIN:")) {
                    username = line.substring(5).trim();
                    Server.log("[CONNECTED] " + username + " from " + socket.getInetAddress());
                    synchronized (Server.class) {
                        send("UPDATE:" + Server.currentHighestBidder + ":" + Server.currentHighestBid);
                    }
                } else if (line.startsWith("BID:")) {
                    String amountStr = line.substring(4).trim();
                    try {
                        double amount = Double.parseDouble(amountStr);
                        processBid(amount);
                    } catch (NumberFormatException e) {
                        send("REJECTED:Invalid bid amount.");
                        Server.log("[REJECTED] " + username + " sent invalid amount: " + amountStr);
                    }
                }
            }
        } catch (IOException e) {
            Server.log("[DISCONNECTED] " + username + " (connection lost)");
        } finally {
            Server.log("[LEFT] " + username);
            Server.removeClient(this);
            close();
        }
    }

    private void processBid(double amount) {
        synchronized (Server.class) {
            if (amount > Server.currentHighestBid) {
                Server.currentHighestBid = amount;
                Server.currentHighestBidder = username;
                Server.log("[BID ACCEPTED] " + username + " bid " + amount);
                Server.broadcast("UPDATE:" + username + ":" + amount);
            } else {
                String msg = "Your bid of " + amount + " is too low. Current highest is " + Server.currentHighestBid;
                send("REJECTED:" + msg);
                Server.log("[BID REJECTED] " + username + " bid " + amount + " (too low)");
            }
        }
    }

    public void send(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    public void close() {
        try {
            socket.close();
        } catch (IOException ignored) {}
    }
}
