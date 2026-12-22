package com.zamarron.epistolium.network;

import com.zamarron.epistolium.core.TopicManager;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;

/** Starts a TCP server with a port and passes incoming requests to ProtocolHandler. */

public class BrokerServer {
    private final ServerSocket serverSocket;

    /** Initializes a new ServerSocket using a given port. */

    public BrokerServer(int port) throws IOException {
        serverSocket = new ServerSocket(port);
    }

    /** Starts a new server with its own TopicManager and ProtocolHandler. */

    public void start() throws IOException {
        final TopicManager topicManager = new TopicManager();
        final ProtocolHandler protocolHandler = new ProtocolHandler(topicManager);
        System.out.println("Waiting for client on port " + serverSocket.getLocalPort());
        while(!serverSocket.isClosed()) {
            try (Socket client = serverSocket.accept()) {
                System.out.println("Connected to client on port " + serverSocket.getLocalPort());
                BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
                PrintWriter out = new PrintWriter(client.getOutputStream(), true);
                String line = in.readLine();
                while (line != null) {
                    System.out.println(line);
                    out.println(protocolHandler.reply(line));
                    line = in.readLine();
                }
            }
            catch (SocketException e) {
                System.out.println("Client on port " + serverSocket.getLocalPort() + " has closed");
            }
        }
    }

    /** Stops the server. */

    public void stop() throws IOException {
        serverSocket.close();
    }

    /** Returns the local port of the server. */

    public int getPort() {
        return serverSocket.getLocalPort();
    }

    public static void main(String[] args) throws IOException {
        new BrokerServer(9092).start();
    }

}
