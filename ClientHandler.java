import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.StringTokenizer;

public class ClientHandler implements Runnable {
    private final Socket clientSocket;

    public ClientHandler(Socket socket) {
        this.clientSocket = socket;
    }

    @Override
    public void run() {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)
        ) {
            String request = in.readLine();
            if (request != null) {
                System.out.println("Received from client: " + request);
                String response = processRequest(request);
                out.println(response);
                System.out.println("Sent to client: " + response);
            }
        } catch (Exception e) {
            System.err.println("Error handling client: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (Exception e) {
                // ignore
            }
        }
    }

    private String processRequest(String request) {
        // Use StringTokenizer (as suggested in appendix) or split
        StringTokenizer tokenizer = new StringTokenizer(request);
        
        if (!tokenizer.hasMoreTokens()) {
            return "400 Bad Request: Empty request";
        }
        String command = tokenizer.nextToken().toUpperCase();

        if (tokenizer.countTokens() != 2) {
            // Handles "Too many arguments"  or too few
            return "400 Bad Request: Requires 2 operands";
        }

        try {
            double op1 = Double.parseDouble(tokenizer.nextToken());
            double op2 = Double.parseDouble(tokenizer.nextToken());
            double result = 0;

            switch (command) {
                case "ADD":
                    result = op1 + op2;
                    break;
                case "SUB":
                    result = op1 - op2;
                    break;
                case "MUL":
                    result = op1 * op2;
                    break;
                case "DIV":
                    if (op2 == 0) {
                        // Handles "divided by zero" 
                        return "401 Calculation Error: Divided by zero";
                    }
                    result = op1 / op2;
                    break;
                default:
                    return "500 Server Error: Invalid command";
            }
            // Successful response
            return "200 " + result;

        } catch (NumberFormatException e) {
            return "400 Bad Request: Operands must be numbers";
        }
    }
}