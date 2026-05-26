package oxoo2a;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ConcurrentHashMap;

public class nc_tcp {

    // Aufgabe 4
    private static final ConcurrentHashMap<String, PrintWriter> activeClients = new ConcurrentHashMap<>();
    private static BufferedReader br = null;

    private static void fatal ( String comment ) {
        System.out.println(comment);
        System.exit(-1);
    }

    //MAIN
    public static void main(String[] args) throws IOException {
        if (args.length != 2)
            fatal("Usage: \"<netcat> -l <port>\" or \"netcat <ip> <port>\"");
        int port = Integer.parseInt(args[1]);
        if (args[0].equalsIgnoreCase("-l"))
            Server(port); // für Aufgabe 4
        else
            Client(args[0], port); // für Aufgabe 3
    }

    // Server (Aufgabe 4)
    private static void Server ( int port ) throws IOException {
        ServerSocket s = new ServerSocket(port);
        System.out.println("TCP Chat-Server gestartet auf Port " + port + ". Warte auf Clients...");
        while (true) {
            Socket client = s.accept();
            System.out.println("Neuer Client hat sich verbunden: " + client.getRemoteSocketAddress());
            Thread t = new Thread(() -> serveClient(client));
            t.start();
        }
    }

    private static void serveClient ( Socket clientConnection ) {
        String clientName = null;
        try (
                BufferedReader r = new BufferedReader(new InputStreamReader(clientConnection.getInputStream(), "UTF-8"));
                PrintWriter w = new PrintWriter(clientConnection.getOutputStream(), true)
        ) {
            w.println("Willkommen auf dem Server!");
            w.println("Bitte registrieren Sie sich mit: register <IhrName>");

            String line;
            while ((line = r.readLine()) != null) {
                if (line.equalsIgnoreCase("stop")) {
                    break;
                }

                // 1. register <name>
                if (line.startsWith("register ")) {
                    String[] parts = line.split(" ", 2);
                    if (parts.length < 2 || parts[1].trim().isEmpty()) {
                        w.println("Fehler: Bitte einen gültigen Namen angeben.");
                        continue;
                    }
                    String chosenName = parts[1].trim();

                    if (activeClients.containsKey(chosenName)) {
                        w.println("Fehler: Dieser Name ist bereits vergeben!");
                    } else {
                        clientName = chosenName;
                        activeClients.put(clientName, w);
                        w.println("Registrierung erfolgreich! Hallo " + clientName);
                        w.println("Verfügbare Befehle: send <Empfängername> <Nachricht>");
                        w.println("Aktive Clients: " + activeClients.keySet());
                    }
                }
                // 2. send <Empfängername> <Nachricht>
                else if (line.startsWith("send ")) {
                    if (clientName == null) {
                        w.println("Fehler: Sie müssen sich zuerst registrieren!");
                        continue;
                    }

                    String[] parts = line.split(" ", 3);
                    if (parts.length < 3) {
                        w.println("Fehler: Unvollständig. Format: send <Empfängername> <Nachricht>");
                        continue;
                    }

                    String recipient = parts[1];
                    String message = parts[2];

                    PrintWriter recipientWriter = activeClients.get(recipient);
                    if (recipientWriter != null) {
                        // Nachricht an den Empfänger weiterleiten
                        recipientWriter.println("[" + clientName + " an Sie]: " + message);
                        w.println("[System]: Nachricht an " + recipient + " gesendet.");
                    } else {
                        w.println("Fehler: Client '" + recipient + "' ist offline.");
                    }
                }
                // Unbekannter Befehl
                else {
                    w.println("Unbekannter Befehl. Nutzen Sie 'register' oder 'send'.");
                }
            }
        }
        catch (IOException e) {
            System.out.println("Verbindung zu einem Client unterbrochen.");
        }
        finally {
            if (clientName != null) {
                activeClients.remove(clientName);
                System.out.println("Client '" + clientName + "' hat den Server verlassen.");
            }
            try {
                clientConnection.close();
            } catch (IOException e) {

            }
        }
    }


    // (Aufgabe 3
    private static void Client ( String serverHost, int serverPort ) throws IOException {
        InetAddress serverAddress = InetAddress.getByName(serverHost);
        Socket serverConnect = new Socket(serverAddress, serverPort);

        System.out.println("Verbunden mit dem Server! (Beenden mit 'stop')\n");

        // Hintergrund-Thread
        Thread receiveThread = new Thread(() -> {
            try {
                BufferedReader r = new BufferedReader(new InputStreamReader(serverConnect.getInputStream(), "UTF-8"));
                String serverLine;
                while ((serverLine = r.readLine()) != null) {
                    System.out.println(serverLine);
                }
            } catch (IOException e) {
                System.out.println("Verbindung zum Server verloren.");
            }
        });
        receiveThread.setDaemon(true);
        receiveThread.start();

        // Haupt-Thread
        PrintWriter w = new PrintWriter(serverConnect.getOutputStream(), true);
        String line;
        do {
            line = readString();
            if (line == null || line.equalsIgnoreCase("stop")) {
                break;
            }
            w.println(line);
        } while (true);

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
                System.out.printf("Exception: %s\n", e.getMessage());
                again = true;
            }
        } while (again);
        return input;
    }
}