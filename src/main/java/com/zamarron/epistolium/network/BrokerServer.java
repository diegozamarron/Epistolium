package com.zamarron.epistolium.network;

import com.zamarron.epistolium.core.TopicManager;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Starts a TCP server with a port and passes incoming requests to ProtocolHandler. */

public class BrokerServer {
    private final ServerSocket serverSocket;
    // set to store open connections so we can close them later
    private final Set<Socket> clients = ConcurrentHashMap.newKeySet();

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
            try {
                Socket client = serverSocket.accept();
                clients.add(client);
                // start a new virtual thread everytime the server accepts a new client
                Thread.ofVirtual().start(() -> {
                    try (client) {
                        System.out.println("Connected to client " + client.getPort() + " on port " + serverSocket.getLocalPort());
                        BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
                        PrintWriter out = new PrintWriter(client.getOutputStream(), true);
                        String line = in.readLine();
                        while (line != null) {
                            System.out.println(line);
                            out.println(protocolHandler.reply(line));
                            line = in.readLine();
                        }
                    }
                    catch (IOException e) {
                        if(!serverSocket.isClosed()) {
                            System.out.println("client " + client.getPort() + " on port " + serverSocket.getLocalPort() + " has closed");
                        }
                    }
                    // remove client from clients regardless of normal closure or crash
                    finally {
                        clients.remove(client);
                    }
                });
            }
            catch (IOException e) {
                if (!serverSocket.isClosed()) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        }
    }

    /** Stops the server and closes all active connections. */

    public void stop() throws IOException {
        serverSocket.close();
        for (Socket client : clients) {
            try {
                client.close();
            }
            catch (IOException e) {
                System.out.println("Error closing client " + client.getPort() + " on port " + client.getLocalPort());
            }
        }
    }

    /** Returns the local port of the server. */

    public int getPort() {
        return serverSocket.getLocalPort();
    }

    public static void main(String[] args) throws IOException {
        new BrokerServer(9092).start();
    }

}
