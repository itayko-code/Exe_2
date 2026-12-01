package quotes;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Scanner;


public class QouteUDPClient {

	public static void main(String[] args) {
        String host = "localhost";
        int port = 8080;

        try (DatagramSocket socket = new DatagramSocket();
             Scanner scanner = new Scanner(System.in)) {

            InetAddress serverAddress = InetAddress.getByName(host);
            byte[] receiveBuffer = new byte[1024];

            System.out.println("Type 'GET' for a random quote or 'exit' to quit:");

            while (true) {
                String message = scanner.nextLine().trim();

                if (!message.equals("GET") && !message.equals("exit")) {
                    System.out.println("Please enter 'GET' or 'exit'.");
                    continue;
                }

                byte[] sendBuffer = message.getBytes();
                DatagramPacket sendPacket = new DatagramPacket(sendBuffer, sendBuffer.length, serverAddress, port);
                socket.send(sendPacket);

                if (message.equals("exit")) {
                    System.out.println("Closing client.");
                    break;
                }

                DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
                socket.receive(receivePacket);

                String quote = new String(receivePacket.getData(), 0, receivePacket.getLength());
                System.out.println("Quote: " + quote);
            }
        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
        }
    }
}