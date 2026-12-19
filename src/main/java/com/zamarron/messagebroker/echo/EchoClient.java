package com.zamarron.messagebroker.echo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class EchoClient {

    static void main(String args[]) throws IOException {
        try (Socket socket = new Socket("localhost", 9092);) {
            System.out.println("Connected to Server");
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out.println("hello");
            out.println("not null");
            String line = in.readLine();
            System.out.println("Client received: " + line);
        }
    }
}
