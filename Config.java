import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

// A simple class to hold server configuration
class ServerInfo {
    String ip;
    int port;

    ServerInfo(String ip, int port) {
        this.ip = ip;
        this.port = port;
    }
}

public class Config {
    private static final String CONFIG_FILE = "server_info.dat";
    private static final String DEFAULT_IP = "localhost";
    private static final int DEFAULT_PORT = 1234;

    public static ServerInfo loadConfig() {
        try (Scanner scanner = new Scanner(new File(CONFIG_FILE))) {
            String ip = scanner.nextLine();
            int port = Integer.parseInt(scanner.nextLine());
            System.out.println("Config loaded from " + CONFIG_FILE);
            return new ServerInfo(ip, port);
        } catch (FileNotFoundException e) {
            System.out.println("Config file not found. Using defaults.");
            return new ServerInfo(DEFAULT_IP, DEFAULT_PORT);
        } catch (Exception e) {
            System.out.println("Error reading config file. Using defaults.");
            return new ServerInfo(DEFAULT_IP, DEFAULT_PORT);
        }
    }
}