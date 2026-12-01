package quotes;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Random;

public class QuoteUDPServer {
    public static void main(String[] args) {
        int port = 8080;
        String[] quotes = {
            "The only way to do great work is to love what you do.",
            "Talk is cheap. Show me the code.",
            "First, solve the problem. Then, write the code.",
            "Simplicity is the soul of efficiency.",
            "Stay hungry, stay foolish."
        };

        Random random = new Random();

        try (DatagramSocket socket = new DatagramSocket(port)) {
            System.out.println("UDP Quote Server is listening on port " + port + "...");

            byte[] receiveBuffer = new byte[1024];

            while (true) {
                DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
                socket.receive(receivePacket);

                String message = new String(receivePacket.getData(), 0, receivePacket.getLength()).trim();

                if (message.equals("exit")) {
                    System.out.println("Exit command received. Closing server.");
                    break;
                }

                if (message.equals("GET")) {
                    System.out.println("Request received from client.");
                    String quote = quotes[random.nextInt(quotes.length)];
                    byte[] sendBuffer = quote.getBytes();

                    InetAddress clientAddress = receivePacket.getAddress();
                    int clientPort = receivePacket.getPort();

                    DatagramPacket sendPacket = new DatagramPacket(sendBuffer, sendBuffer.length, clientAddress, clientPort);
                    socket.send(sendPacket);
                }
            }
        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}

