package calculator;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class CalculatorTCPServer {
    public static void main(String[] args) {
        int port = 9090;

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server is listening on port " + port + "...");

            while (true) {
                try (Socket clientSocket = serverSocket.accept();
                     BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                     PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {

                    System.out.println("Client connected.");
                    Double lastResult = null;
                    String expression;

                    while ((expression = in.readLine()) != null) {
                        if (expression.equals("exit")) {
                            System.out.println("Client disconnected.");
                            break;
                        }

                        System.out.println("Received expression: " + expression);
                        String response = evaluateExpression(expression, lastResult);

                        if (!response.startsWith("Error:")) {
                            lastResult = Double.parseDouble(response);
                        }

                        out.println(response);
                    }
                } catch (IOException e) {
                    System.out.println("Client connection error: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    private static String evaluateExpression(String expression, Double lastResult) {
        String[] parts = expression.split(" ", -1);
        if (parts.length != 3) {
            return "Error: Invalid expression";
        }

        String op = parts[1];
        if (!op.equals("+") && !op.equals("-") && !op.equals("*") && !op.equals("/")) {
            return "Error: Invalid expression";
        }

        double num1;
        double num2;

        if (parts[0].equals("ANS")) {
            if (lastResult == null) {
                return "Error: No previous result";
            }
            num1 = lastResult;
        } else {
            try {
                num1 = Double.parseDouble(parts[0]);
            } catch (NumberFormatException e) {
                return "Error: Invalid expression";
            }
        }

        if (parts[2].equals("ANS")) {
            if (lastResult == null) {
                return "Error: No previous result";
            }
            num2 = lastResult;
        } else {
            try {
                num2 = Double.parseDouble(parts[2]);
            } catch (NumberFormatException e) {
                return "Error: Invalid expression";
            }
        }

        double result;
        switch (op) {
            case "+":
                result = num1 + num2;
                break;
            case "-":
                result = num1 - num2;
                break;
            case "*":
                result = num1 * num2;
                break;
            case "/":
                if (num2 == 0) {
                    return "Error: Division by zero";
                }
                result = num1 / num2;
                break;
            default:
                return "Error: Invalid expression";
        }

        if (result == (long) result) {
            return String.valueOf((long) result);
        }
        return String.valueOf(result);
    }
}
