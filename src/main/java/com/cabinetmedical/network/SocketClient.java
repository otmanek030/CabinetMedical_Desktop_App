package com.cabinetmedical.network;

import java.io.*;
import java.net.*;

/**
 * Basic Socket Client for connecting to the server.
 */
public class SocketClient {

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    public SocketClient(String host, int port) throws IOException {
        socket = new Socket(host, port);
        out = new PrintWriter(socket.getOutputStream(), true);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        System.out.println("Connected to server: " + host + ":" + port);
    }

    public void sendMessage(String message) {
        out.println(message);
    }

    public String receiveMessage() throws IOException {
        return in.readLine();
    }

    public void close() {
        try {
            in.close();
            out.close();
            socket.close();
        } catch (IOException e) {
            System.err.println("Error closing client: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        try {
            SocketClient client = new SocketClient("localhost", 12345);
            client.sendMessage("Hello, Server!");
            System.out.println("Server response: " + client.receiveMessage());
            client.close();
        } catch (IOException e) {
            System.err.println("Client error: " + e.getMessage());
        }
    }
}