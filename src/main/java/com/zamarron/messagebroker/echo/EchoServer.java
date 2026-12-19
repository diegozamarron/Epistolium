package com.zamarron.messagebroker.echo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class EchoServer {

    public static void main(String[] args) throws IOException {
        try(ServerSocket server = new ServerSocket(9092)) {
            System.out.println("EchoServer started");
            try (Socket client = server.accept()) {
                System.out.println("Client accepted");
                BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
                PrintWriter out = new PrintWriter(client.getOutputStream(), true);
                String line = in.readLine();
                while (line != null) {
                    System.out.println("Server received: " + line);
                    out.println(line);
                    line = in.readLine();
                }
            }
        }
    }

}
