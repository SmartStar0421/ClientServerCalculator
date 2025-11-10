import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) {
        // 1. Load configuration 
        ServerInfo config = Config.loadConfig();
        System.out.println("Attempting to connect to " + config.ip + ":" + config.port);

        try (Scanner consoleScanner = new Scanner(System.in)) {
            while (true) {
                // 2. Get arithmetic expression from user 
                System.out.print("\nEnter expression (e.g., ADD 10 20) or 'exit' to quit: ");
                String input = consoleScanner.nextLine();

                if (input.equalsIgnoreCase("exit")) {
                    break;
                }

                // 3. Send to server and get response
                try (
                    Socket socket = new Socket(config.ip, config.port);
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))
                ) {
                    // Send request
                    out.println(input);

                    // Read response
                    String response = in.readLine();
                    
                    // 4. Parse the protocol response and print
                    parseResponse(response);

                } catch (Exception e) {
                    System.err.println("Connection error: " + e.getMessage());
                }
            }
        }
        System.out.println("Client shutting down.");
    }

    private static void parseResponse(String response) {
        if (response == null || response.isEmpty()) {
            System.out.println("Server: (No response)");
            return;
        }

        String[] parts = response.split(" ", 2);
        String code = parts[0];
        String payload = (parts.length > 1) ? parts[1] : "";

        switch (code) {
            case "200":
                System.out.println("Answer: " + payload); // 
                break;
            case "400":
            case "401":
            case "500":
                System.out.println("Error message: " + payload); // [cite: 61, 63]
                break;
            default:
                System.out.println("Server: (Unrecognized response) " + response);
        }
    }
}