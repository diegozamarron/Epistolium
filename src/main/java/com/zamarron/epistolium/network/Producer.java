package com.zamarron.epistolium.network;

import com.zamarron.epistolium.core.MessageLocation;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/** Client that connects to a server and handles creating topics and publishing messages. */

public class Producer implements AutoCloseable {
    private final PrintWriter out;
    private final BufferedReader in;

    /** Creates a new client that connects to the server using a host and a port. */

    public Producer(String host, int port) throws IOException {
        Socket socket = new Socket(host, port);
        System.out.println("Connected to Server");
        out = new PrintWriter(socket.getOutputStream(), true);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    }

    /** Sends command to server to create a topic using a name and a partition count. */

    public void createTopic(String topicName, int partitionCount) throws IOException {
        out.println("create " + topicName + " " + partitionCount);
        String line = in.readLine();
        if(line == null){
            throw new IOException("Server closed the connection");
        }
        String[] split = line.split(" ");
        if(split[0].equals("Error:")){
            throw new IllegalArgumentException(line);
        }
    }

    /** Publishes a message to the server using a topic name, key, and message. Returns a MessageLocation object. */

    public MessageLocation publish(String topicName, String key, String message) throws IOException {
        out.println("publish " + topicName + " " + key + " " + message);
        String line = in.readLine();
        if(line == null){
            throw new IOException("Server closed the connection");
        }
        String[] split = line.split(" ");
        if(split[0].equals("Error:")){
            throw new IllegalArgumentException(line);
        }
        return new MessageLocation(Integer.parseInt(split[2]), Integer.parseInt(split[3]));
    }

    public void close() throws IOException {
        out.close();
        in.close();
    }

}
