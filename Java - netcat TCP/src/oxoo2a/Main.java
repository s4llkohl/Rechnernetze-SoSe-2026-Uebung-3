package oxoo2a;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class Main {

    private static void fatal(String comment) {
        System.out.println(comment);
        System.exit(-1);
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 3) {
            fatal("Usage: java oxoo2a.Main <server-ip> <server-port> <name>");
        }

        String serverIp = args[0];
        int serverPort = Integer.parseInt(args[1]);
        String name = args[2];

        Socket socket = new Socket(serverIp, serverPort);

        BufferedReader serverIn = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
        );

        PrintWriter serverOut = new PrintWriter(
                socket.getOutputStream(),
                true
        );

        BufferedReader consoleIn = new BufferedReader(
                new InputStreamReader(System.in)
        );

        System.out.println("Mit Server verbunden: " + serverIp + ":" + serverPort);

        /*
         * Registrierung beim Server.
         * Laut Aufgabenstellung muss nach erfolgreicher Verbindung
         * der Befehl "register <IhrName>" gesendet werden.
         */
        serverOut.println("register " + name);
        System.out.println("Registrierung gesendet: register " + name);

        /*
         * Thread zum dauerhaften Empfangen von Nachrichten vom Server.
         * Dieser Thread läuft parallel zur Benutzereingabe.
         */
        Thread receiverThread = new Thread(() -> {
            try {
                String line;
                while ((line = serverIn.readLine()) != null) {
                    System.out.println();
                    System.out.println(line);
                    System.out.print("> ");
                }
            } catch (IOException e) {
                System.out.println("Verbindung zum Server wurde beendet.");
            }
        });

        receiverThread.start();

        System.out.println();
        System.out.println("TCP-Chat-Client gestartet.");
        System.out.println("Gib Befehle oder Nachrichten ein.");
        System.out.println("Mit 'exit' wird der Client beendet.");
        System.out.println();

        /*
         * Hauptthread liest Eingaben von der Konsole und sendet sie an den Server.
         * Die TCP-Verbindung bleibt dabei die ganze Zeit geöffnet.
         */
        while (true) {
            System.out.print("> ");
            String input = consoleIn.readLine();

            if (input == null) {
                continue;
            }

            if (input.equalsIgnoreCase("exit")) {
                socket.close();
                System.out.println("Client beendet.");
                break;
            }

            serverOut.println(input);
        }
    }
}