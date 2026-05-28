package oxoo2a;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;

public class ChatTCP {

    private static BufferedReader br = null;

    public static void main(String[] args) throws IOException {
        if (args.length != 2) {
            System.out.println("Usage: ChatTCP <ip> <port>");
            System.exit(-1);
        }
        Client(args[0], Integer.parseInt(args[1]));
    }

    private static void Client(String serverHost, int serverPort) throws IOException {
        InetAddress serverAddress = InetAddress.getByName(serverHost);
        Socket serverConnect = new Socket(serverAddress, serverPort);
        PrintWriter w = new PrintWriter(serverConnect.getOutputStream(), true);
        BufferedReader r = new BufferedReader(new InputStreamReader(serverConnect.getInputStream()));

        Thread receiver = new Thread(() -> {
            try {
                String line;
                while ((line = r.readLine()) != null)
                    System.out.println("\n[Server]: " + line);
            } catch (IOException e) {
                System.out.println("Verbindung getrennt.");
            }
        });
        receiver.setDaemon(true);
        receiver.start();

        String line;
        do {
            line = readString();
            w.println(line);
        } while (!line.equalsIgnoreCase("stop"));

        serverConnect.close();
    }

    private static String readString() {
        try {
            if (br == null) br = new BufferedReader(new InputStreamReader(System.in));
            return br.readLine();
        } catch (Exception e) { return "stop"; }
    }
}
