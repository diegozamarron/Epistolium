package com.zamarron.messagebroker.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ClientTest {

    static void main(String args[]) throws IOException {
        Scanner scanner = new Scanner(System.in);
        String input, line;
        try (Socket socket = new Socket("localhost", 9092);) {
            System.out.println("Connected to Server");
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            while (true) {
                input = scanner.nextLine();
                out.println(input);
                line = in.readLine();
                System.out.println("Client received: " + line);
            }
        }
    }
}
