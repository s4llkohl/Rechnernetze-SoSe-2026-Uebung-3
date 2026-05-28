package oxoo2a;

import java.io.*;
import java.net.*;
import java.util.concurrent.ConcurrentHashMap;

public class ChatServer {

    private static final ConcurrentHashMap<String, PrintWriter> clients = new ConcurrentHashMap<>();

    public static void main(String[] args) throws IOException {
        if (args.length != 1) { System.out.println("Usage: ChatServer <port>"); System.exit(-1); }
        ServerSocket s = new ServerSocket(Integer.parseInt(args[0]));
        System.out.println("Server läuft auf Port " + args[0]);

        while (true) {
            Socket client = s.accept();
            new Thread(() -> serveClient(client)).start();
        }
    }
    
    private static void serveClient(Socket conn) {
        String name = null;
        try {
            BufferedReader r = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            PrintWriter    w = new PrintWriter(conn.getOutputStream(), true);

            w.println("Willkommen! Bitte registrieren: register <Name>");

            String line;
            while ((line = r.readLine()) != null) {
                String[] parts = line.trim().split("\\s+", 3);

                if (parts[0].equalsIgnoreCase("register")) {
                    // ── Registrierung ──────────────────────────────────
                    if (parts.length < 2) { w.println("Syntax: register <Name>"); continue; }
                    name = parts[1];
                    clients.put(name, w);
                    w.println("Registriert als: " + name);
                    w.println("Befehle: send <Empfänger> <Nachricht> | stop");
                    w.println("Aktive Clients: " + String.join(", ", clients.keySet()));
                    System.out.println("[+] " + name + " verbunden");

                } else if (parts[0].equalsIgnoreCase("send")) {
                    // ── Nachricht weiterleiten ──────────────────────────
                    if (name == null)  { w.println("Bitte zuerst registrieren."); continue; }
                    if (parts.length < 3) { w.println("Syntax: send <Empfänger> <Nachricht>"); continue; }
                    String target = parts[1];
                    String msg    = parts[2];
                    PrintWriter tw = clients.get(target);
                    if (tw == null)  { w.println("Unbekannter Client: " + target); continue; }
                    tw.println("[" + name + "]: " + msg);   // Empfänger bekommt Nachricht
                    w.println("→ " + target + ": " + msg);  // Bestätigung an Sender

                } else if (parts[0].equalsIgnoreCase("stop")) {
                    break;

                } else {
                    w.println("Unbekanntes Kommando. Befehle: register, send, stop");
                }
            }
        } catch (IOException e) {
            System.out.println("Fehler: " + e.getMessage());
        } finally {
            if (name != null) { clients.remove(name); System.out.println("[-] " + name + " getrennt"); }
            try { conn.close(); } catch (IOException ignored) {}
        }
    }
}
