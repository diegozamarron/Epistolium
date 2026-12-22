package com.zamarron.epistolium.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Arrays;

/** Client that connects to a server and handles reading Messages. */

public class Consumer implements AutoCloseable {
    private int offset;
    private final String topicName;
    private final int partitionNum;
    private final BufferedReader in;
    private final PrintWriter out;

    /** Creates a new client that connects to the server using a host and a port. It then stores a topic name and partition number to enable reading. */

    public Consumer(String host, int port, String topicName, int partitionNum) throws IOException {
        offset = 0;
        this.topicName = topicName;
        this.partitionNum = partitionNum;
        Socket socket = new Socket(host, port);
        out = new PrintWriter(socket.getOutputStream(), true);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    }

    /** Reads a message from the server and returns it as a String using stored topic name and partition number. Advances to next message on successful read and returns null when there is no new message. */

    public String read() throws IOException {
        out.println("read " + topicName + " " + partitionNum + " " + offset);
        String line = in.readLine();
        if(line == null){
            throw new IOException("Server closed the connection");
        }
        String[] split = line.split(" ");
        if(split[0].equals("Error:")){
            throw new IllegalArgumentException(line);
        }
        if(line.equals("null")){
            return null;
        }
        offset++;
        split = Arrays.copyOfRange(split, 1, split.length);
        line = String.join(" ", split);
        return line;
    }

    public void close() throws IOException {
        in.close();
        out.close();
    }
}
