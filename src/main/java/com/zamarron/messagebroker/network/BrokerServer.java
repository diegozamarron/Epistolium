package com.zamarron.messagebroker.network;

import com.zamarron.messagebroker.core.TopicManager;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;

public class BrokerServer {

    public static void main(String[] args) throws IOException {
        final TopicManager topicManager = new TopicManager();
        final ProtocolHandler protocolHandler = new ProtocolHandler(topicManager);
        try(ServerSocket serverSocket = new ServerSocket(9092)){
            System.out.println("Waiting for client on port 9092");
            while(true) {
                try (Socket client = serverSocket.accept()) {
                    System.out.println("Connected to client on port 9092");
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
                    System.out.println("Client on port 9092 has unexpectedly closed");
                }
            }
        }
    }

}
