import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {
    // Default port, in case config isn't used server-side
    private static final int DEFAULT_PORT = 1234;
    private static final int THREAD_POOL_SIZE = 10; // Handle 10 clients at once

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        
        // Optional: Read port from a server-side config if needed
        // For this assignment, we'll just use the default.
        
        ExecutorService pool = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
        System.out.println("Calculator Server started. Listening on port " + port);

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                // Wait for a client to connect
                Socket clientSocket = serverSocket.accept();
                System.out.println("New client connected: " + clientSocket.getInetAddress());

                // Create a new task for the client and submit to the thread pool
                Runnable clientHandler = new ClientHandler(clientSocket);
                pool.execute(clientHandler);
            }
        } catch (Exception e) {
            System.err.println("Server exception: " + e.getMessage());
            e.printStackTrace();
        } finally {
            pool.shutdown();
        }
    }
}