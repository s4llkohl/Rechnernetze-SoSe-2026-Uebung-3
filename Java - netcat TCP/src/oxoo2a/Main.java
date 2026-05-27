/*
Aufgabe 3
package oxoo2a;


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

public class Main {

    private static void fatal ( String comment ) {
        System.out.println(comment);
        System.exit(-1);
    }

    // ************************************************************************
    // MAIN
    // ************************************************************************
    public static void main(String[] args) throws IOException {
        if (args.length != 2)
            fatal("Usage: \"<netcat> -l <port>\" or \"netcat <ip> <port>\"");
        int port = Integer.parseInt(args[1]);
        if (args[0].equalsIgnoreCase("-l"))
            Server(port);
        else
            Client(args[0],port);
    }

    // ************************************************************************
    // Server
    // ************************************************************************
    private static void Server ( int port ) throws IOException {
        ServerSocket s = new ServerSocket(port);

        Socket client = s.accept();

        Thread receiveThread = new Thread(() -> receive(client));
        receiveThread.start();

        PrintWriter w = new PrintWriter(client.getOutputStream(),true);

        String line;
        do {
            line = readString();
            w.println(line);
        } while (!line.equalsIgnoreCase("stop"));

        client.close();
        s.close();
    }

    private static void receive ( Socket connection ) {
        try {
            BufferedReader r = new BufferedReader(
                    new InputStreamReader(connection.getInputStream()));

            String line;

            do {
                line = r.readLine();
                System.out.println(line);
            } while (!line.equalsIgnoreCase("stop"));

        }
        catch (IOException e) {
            System.out.println("IOException");
        }
    }

    // ************************************************************************
    // Client
    // ************************************************************************
    private static void Client(String serverHost, int serverPort) throws IOException {

        InetAddress serverAddress = InetAddress.getByName(serverHost);
        Socket serverConnect = new Socket(serverAddress, serverPort);

        PrintWriter w = new PrintWriter(serverConnect.getOutputStream(), true);

        // Empfangs-Thread starten
        Thread t = new Thread(() -> receive(serverConnect));
        t.start();

        // 1. Registrierung
        System.out.println("Register with: register <Name>");
        String line = readString();
        w.println(line);

        // 2. Chatmodus
        while (true) {
            line = readString();
            w.println(line);

            if (line.equalsIgnoreCase("stop")) {
                break;
            }
        }

        serverConnect.close();
    }

    private static String readString () {
        boolean again = false;
        String input = null;
        do {
            try {
                if (br == null)
                    br = new BufferedReader(new InputStreamReader(System.in));
                input = br.readLine();
            }
            catch (Exception e) {
                System.out.printf("Exception: %s\n",e.getMessage());
                again = true;
            }
        } while (again);
        return input;
    }

    private static BufferedReader br = null;
}

 */

//Aufgabe 4
package oxoo2a;

import java.io.*;
import java.net.*;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Main {

    private static final Map<String, PrintWriter> clients = new ConcurrentHashMap<>();

    public static void main(String[] args) throws Exception {

        int port = 5001;

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Chat Server gestartet auf Port " + port);

            while (true) {
                Socket client = serverSocket.accept();
                new Thread(() -> handleClient(client)).start();
            }
        }
    }

    private static void handleClient(Socket socket) {

        String name = null;

        try {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            out.println("=== Commands ===");
            out.println("help              -> zeigt diese Hilfe");
            out.println("clientlist        -> zeigt alle verbundenen Clients");
            out.println("send <name> <msg> -> private Nachricht");
            out.println("sendall <msg>     -> Nachricht an alle");
            out.println("register <name>   -> registriere dich");

            String line;

            while ((line = in.readLine()) != null) {

                // =========================
                // REGISTER
                // =========================
                if (line.startsWith("register ")) {
                    name = line.substring(9).trim();
                    clients.put(name, out);
                    System.out.println(name + " registered");
                    out.println("OK registered as " + name);
                }

                // =========================
                // HELP
                // =========================
                else if (line.equals("help")) {
                    out.println("=== Commands ===");
                    out.println("help              -> zeigt diese Hilfe");
                    out.println("clientlist        -> zeigt alle verbundenen Clients");
                    out.println("send <name> <msg> -> private Nachricht");
                    out.println("sendall <msg>     -> Nachricht an alle");
                    out.println("register <name>   -> registriere dich");
                }

                // =========================
                // CLIENTLIST
                // =========================
                else if (line.equals("clientlist")) {
                    out.println("=== Clients ===");
                    for (String clientName : clients.keySet()) {
                        out.println(clientName);
                    }
                }

                // =========================
                // SENDALL
                // =========================
                else if (line.startsWith("sendall ")) {
                    String msg = line.substring(8);

                    for (PrintWriter writer : clients.values()) {
                        writer.println(name + " (all): " + msg);
                    }
                }

                // =========================
                // SEND PRIVATE
                // =========================
                else if (line.startsWith("send ")) {

                    String[] parts = line.split(" ", 3);

                    if (parts.length < 3) {
                        out.println("Usage: send <name> <msg>");
                        continue;
                    }

                    String target = parts[1];
                    String msg = parts[2];

                    PrintWriter targetOut = clients.get(target);

                    if (targetOut != null) {
                        targetOut.println(name + " (private): " + msg);
                    } else {
                        out.println("User nicht gefunden: " + target);
                    }
                }

                else {
                    out.println("Unknown command. Use 'help'");
                }
            }

        } catch (IOException e) {
            System.out.println("Client disconnected");

        } finally {
            if (name != null) {
                clients.remove(name);
            }
        }
    }
}
