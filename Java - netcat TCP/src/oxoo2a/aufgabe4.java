package oxoo2a;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class aufgabe4 {

    private static final Map<String, ClientHandler> clients = new ConcurrentHashMap<>();

    private static void fatal(String comment) {
        System.out.println(comment);
        System.exit(-1);
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 2 || !args[0].equalsIgnoreCase("-l")) {
            fatal("Usage: \"netcat -l <port>\"");
        }

        int port = Integer.parseInt(args[1]);
        Server(port);
    }

    private static void Server(int port) throws IOException {
        ServerSocket serverSocket = new ServerSocket(port);
        System.out.println("TCP Chat-Server läuft auf Port " + port);

        while (true) {
            Socket clientSocket = serverSocket.accept();
            ClientHandler handler = new ClientHandler(clientSocket);
            Thread thread = new Thread(handler);
            thread.start();
        }
    }

    private static class ClientHandler implements Runnable {

        private final Socket socket;
        private BufferedReader in;
        private PrintWriter out;
        private String name;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream())
                );

                out = new PrintWriter(
                        socket.getOutputStream(),
                        true
                );

                out.println("Willkommen beim TCP Chat-Server.");
                out.println("Bitte registrieren mit: register <Name>");

                String line;

                while ((line = in.readLine()) != null) {

                    if (line.equalsIgnoreCase("stop")) {
                        break;
                    }

                    if (line.startsWith("register ")) {
                        register(line);
                    } else if (line.startsWith("send ")) {
                        sendMessage(line);
                    } else {
                        out.println("Unbekannter Befehl.");
                        out.println("Befehle:");
                        out.println("register <Name>");
                        out.println("send <Empfängername> <Nachricht>");
                        out.println("stop");
                    }
                }

            } catch (IOException e) {
                System.out.println("Client-Verbindung beendet.");
            } finally {
                disconnect();
            }
        }

        private void register(String line) {
            String[] parts = line.split(" ", 2);

            if (parts.length < 2 || parts[1].isBlank()) {
                out.println("Fehler: Bitte Name angeben.");
                return;
            }

            String newName = parts[1].trim();

            if (clients.containsKey(newName)) {
                out.println("Fehler: Name ist bereits vergeben.");
                return;
            }

            if (name != null) {
                clients.remove(name);
            }

            name = newName;
            clients.put(name, this);

            out.println("Registrierung erfolgreich als: " + name);
            out.println("Verfügbare Befehle:");
            out.println("send <Empfängername> <Nachricht>");
            out.println("stop");
            out.println("Aktive Clients: " + clients.keySet());
        }

        private void sendMessage(String line) {
            if (name == null) {
                out.println("Fehler: Bitte zuerst registrieren mit: register <Name>");
                return;
            }

            String[] parts = line.split(" ", 3);

            if (parts.length < 3) {
                out.println("Fehler: Nutzung: send <Empfängername> <Nachricht>");
                return;
            }

            String receiverName = parts[1];
            String message = parts[2];

            ClientHandler receiver = clients.get(receiverName);

            if (receiver == null) {
                out.println("Fehler: Empfänger nicht gefunden.");
                return;
            }

            receiver.out.println("Nachricht von " + name + ": " + message);
            out.println("Nachricht an " + receiverName + " gesendet.");
        }

        private void disconnect() {
            if (name != null) {
                clients.remove(name);
                System.out.println(name + " wurde getrennt.");
            }

            try {
                socket.close();
            } catch (IOException e) {
                System.out.println("Socket konnte nicht geschlossen werden.");
            }
        }
    }
}