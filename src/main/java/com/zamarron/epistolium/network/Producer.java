package com.zamarron.epistolium.network;

import com.zamarron.epistolium.core.MessageLocation;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class Producer implements AutoCloseable {
    private final PrintWriter out;
    private final BufferedReader in;

    public Producer(String host, int port) throws IOException {
        Socket socket = new Socket(host, port);
        System.out.println("Connected to Server");
        out = new PrintWriter(socket.getOutputStream(), true);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    }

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
