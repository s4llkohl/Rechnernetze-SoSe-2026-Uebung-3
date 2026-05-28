# Übung 03

Jana Zuckermandel

## Aufgabe 1
Nachrichten schicken und Empfangen wäre möglich, wenn man zum Beispiel mit Threads arbeitet. Ein Thread könnte dann zum
Empfangen und einer zum Senden genutzt werden.

Bei der TCP-AUfzeichnung sieht man, dass es mehr Details gibt. Zum Beispiel sieht man nicht nur Pakete mit Nachrichten, 
die man ins Terminal eingegeben hat, sondern auch Pakete, die den Verbindungsaufbau oder die Verbindungstrennung zeigen.
Der Verbindungsaufbau zum Beispiel sah bei Wireshark wie folgt aus: 
1 0.000000000   127.0.0.1   127.0.0.1   TCP   56 54579 -> 5000 [SYN] Seq=0 Win=65535 Len=0 MSS=65495 WS=256 SACK_PERM
2 0.000187400   127.0.0.1   127.0.0.1   TCP   56 5000 -> 54579 [SYN, ACK] Seq=0 Ack=1 Win=65535 Len=0 MSS=65495 WS=256 SACK_PERM

Außerdem gibt es bei TCP das Acknowledgment, welches eine Bestätigung ist, dass die gesendete Nachricht angekommen ist.
Gekennzeichnet ist es mit [ACK] z.B. bei dem zweiten Paket. Auch sichtbar im dritten Paket:
3 0.000272800   127.0.0.1   127.0.0.1   TCP   44 54579 -> 5000 [ACK] Seq=1 Ack=1 Win=65280 Len=0

Auch wird die Sequenznummer (Seq), die Acknowledgement Number (Ack) und die Window Size (Win) nur bei TCP angezeigt. 

Bei UDP wird nur die Datenlänge (Len) angezeigt, als zusätzliche Information. Dies wird auch bei TCP angezeigt.

Bei beiden sieht man die Nummer des Pakets, die Zeit, die Source-IP-Adresse, das Ziel-IP-Adresse, Length,Source- und 
Ziel-Port und ebe die Datenlänge.
Bei diesem Paket: 
275 841.496469000    127.0.0.1   127.0.0.1   UDP   33 55534 -> 5000 Len=1
ist 275 die Paketnummer, 
841.496469000 die Zeit, 
127.0.0.1 die Source- und Ziel-IP-Adresse
33 die Länge
55534 -> 5000 die Angabe von welchem Port zu welchem Port das Paket geht
Len=1 die Länge der Nutzdaten im Paket

## Aufgabe 2
### a
```java
public class Main {

    private static void fatal ( String comment ) {
        System.out.println(comment);
        System.exit(-1);
    }

    // ************************************************************************
    // MAIN
    // ************************************************************************
    public static void main(String[] args) throws Exception {
        if (args.length != 2)
            fatal("Usage: \"<netcat> -l <port>\" or \"netcat <ip> <port>\"");
        int port = Integer.parseInt(args[1]);
        if (args[0].equalsIgnoreCase("-l"))
            startServer(Integer.parseInt(args[1]));
        else
            startClient(args[0], Integer.parseInt(args[1]));
    }

    private static final int packetSize = 4096;


    // ************************************************************
    // SERVER
    // ************************************************************

    private static void startServer(int port) throws Exception {

        DatagramSocket socket = new DatagramSocket(port);
        byte[] buffer = new byte[packetSize];

        while (true) {
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            socket.receive(packet);
            String msg = new String(packet.getData(), 0, packet.getLength(), "UTF-8");

            System.out.println(msg);
            String answer = "Nachricht empfangen!";
            byte[] answerData = answer.getBytes("UTF-8");

            DatagramPacket response = new DatagramPacket(answerData, answerData.length, packet.getAddress(), packet.getPort());

            socket.send(response);
        }
    }

    private static void startClient(String host, int port) throws Exception {

        InetAddress address = InetAddress.getByName(host);
        DatagramSocket socket = new DatagramSocket();

        Thread receiver = new Thread(() -> {
            byte[] buffer = new byte[packetSize];

            while (true) {
                try {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    socket.receive(packet);

                    String msg = new String(packet.getData(), 0, packet.getLength(), "UTF-8");

                    System.out.println("\nServer: " + msg);

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        receiver.start();

        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        while (true) {
            String line = br.readLine();
            byte[] data = line.getBytes("UTF-8");
            DatagramPacket packet = new DatagramPacket(data, data.length, address, port);

            socket.send(packet);

            if (line.equalsIgnoreCase("stop")) {
                break;
            }
        }

        socket.close();
    }


    private static String readString () {
        BufferedReader br = null;
        boolean again = false;
        String input = null;
        do {
            // System.out.print("Input: ");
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

    private BufferedReader br = null;
}
```

### b
```java
public class Main {

    private static void fatal(String comment) {
        System.out.println(comment);
        System.exit(-1);
    }

    // ************************************************************************
    // MAIN
    // ************************************************************************
    public static void main(String[] args) throws IOException {
        if (args.length != 2)
            fatal("Usage: \"<netcat> -l <port>\" or \"netcat <ip> <port>\"");

        int ownPort = Integer.parseInt(args[0]);
        DatagramSocket socket = new DatagramSocket(ownPort);
        int packetSize = 4096;

        // **********************************************
        // Empfangs-Thread
        // **********************************************

        Thread receiver = new Thread(() -> {

            byte[] buffer = new byte[packetSize];

            while (true) {
                try {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    socket.receive(packet);

                    String msg = new String(packet.getData(), 0, packet.getLength(), "UTF-8");

                    System.out.println("\nNachricht von " + packet.getAddress().getHostAddress() + packet.getPort() + " : " + msg);
                    
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        receiver.start();

        // **********************************************
        // Senden
        // **********************************************

        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        while (true) {
            String input = br.readLine();
            
            if (input.equalsIgnoreCase("stop")) {
                break;
            }

            if (input.startsWith("send ")) {
                try {
                    String[] parts = input.split(" ", 4);
                    String ip = parts[1];
                    int port = Integer.parseInt(parts[2]);
                    String message = parts[3];
                    InetAddress address = InetAddress.getByName(ip);

                    byte[] data = message.getBytes("UTF-8");

                    DatagramPacket packet = new DatagramPacket(data, data.length, address, port);

                    socket.send(packet);

                } catch (Exception e) {
                    System.out.println("Format: send <ip> <port> <nachricht>");
                }
            }
        }

        socket.close();
    }
}
```

## Aufgabe 3

```java
public class Main {

    private static void fatal ( String comment ) {
        System.out.println(comment);
        System.exit(-1);
    }

    // ************************************************************************
    // MAIN
    // ************************************************************************
    public static void main(String[] args) throws Exception {
        if (args.length != 2)
            fatal("Usage: \"<netcat> -l <port>\" or \"netcat <ip> <port>\"");
        int port = Integer.parseInt(args[1]);
        String host = args[0];

        startClient(host, port);
    }

    // ************************************************************
    // CHAT CLIENT
    // ************************************************************

    private static void startClient(
            String serverHost,
            int serverPort
    ) throws Exception {
        
        InetAddress serverAddress = InetAddress.getByName(serverHost);
        Socket socket = new Socket(serverAddress, serverPort);

        BufferedReader serverReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        Thread receiver = new Thread(() -> {
            try {
                String line;

                while ((line = serverReader.readLine()) != null) {
                    System.out.println(line);
                }

            } catch (Exception e) {
                System.out.println("Verbindung beendet.");
            }
        });

        receiver.start();

        PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);

        BufferedReader keyboard = new BufferedReader(new InputStreamReader(System.in));

        while (true) {
            String input = keyboard.readLine();
            writer.println(input);
            
            if (input.equalsIgnoreCase("stop")) {
                break;
            }
        }

        socket.close();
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
```

## Aufgabe 4

Mit "register <IhrName>" wird wahrscheinlich der eingegebene Name gespeichert und einem Socket zugeordnet. Anschließend
wird dieser dann wahrscheinlich einer Clientliste hinzugefügt.

"help" wird als Sting erkannt und anschließend wird wieder die Liste aller Befehle zurückgegeben.

Da der Server sehr wahrscheinlich eine Liste alle Clients besitzt, wird diese mit "clientlist" zurückgegeben und die
Anzahl der Clients in der Liste ebenfalls.

Mit "send <name> <msg>" kann man eine Nachricht an einen anderen Client schicken. Der Server liest den Zielnamen und
sucht den passenden Client mit Socket und sendet dann die Nachricht an den entsprechenden Client. Dem Empfänger wird
dann angezeigt, von wem die Nachricht kommt und was gesendet wurde.

Mit "sendall <msg>" kann man eine Nachricht an alle verbundenen Clients senden. Der Server iteriert dafür über alle
Clients und sendet jedem die eingegebene Nachricht.

```java
public class Main {

    private static void fatal ( String comment ) {
        System.out.println(comment);
        System.exit(-1);
    }

    private static ConcurrentHashMap<String, PrintWriter> clients = new ConcurrentHashMap<>();

    // ************************************************************************
    // MAIN
    // ************************************************************************
    public static void main(String[] args) throws Exception {
        if (args.length != 2)
            fatal("Usage: \"<netcat> -l <port>\" or \"netcat <ip> <port>\"");
        int port = Integer.parseInt(args[1]);

        if (args[0].equalsIgnoreCase("-l")) {
            startServer(port);
        } else {
            startClient(args[0], port);
        }
    }

    // ************************************************************************
    // Server
    // ************************************************************************
    private static void startServer(int port) throws Exception {

        ServerSocket server = new ServerSocket(port);

        while (true) {
            Socket client = server.accept();
            Thread t = new Thread(() ->
                            serveClient(client));
            t.start();
        }
    }

    private static void serveClient(Socket socket) {

        String username = null;

        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);

            writer.println("Bitte registrieren mit:");
            writer.println("register <name>");

            String line;

            while ((line = reader.readLine()) != null) {
                if (line.startsWith("register ")) {
                    username = line.substring(9).trim();

                    clients.put(username, writer);

                    System.out.println(username + " verbunden.");
                }

                else if (line.startsWith("send ")) {

                    String[] parts = line.split(" ", 3);

                    if (parts.length < 3) {
                        writer.println("Fehlerhafte Eingabe!"
                        );

                        continue;
                    }

                    String target = parts[1];

                    String msg = parts[2];

                    PrintWriter targetWriter = clients.get(target);

                    if (targetWriter != null) {
                        targetWriter.println(username + ": " + msg);
                    } else {
                        writer.println("Client nicht gefunden!");
                    }
                }
                
                else if (line.equalsIgnoreCase("stop")) {
                    break;
                }
                else {
                    writer.println("Unbekannter Befehl");
                }
            }

            socket.close();

            if (username != null) {
                clients.remove(username);

                System.out.println(username + " getrennt.");
            }

        } catch (Exception e) {
            System.out.println("Client-Verbindung beendet.");
        }
    }

    // ************************************************************
    // CLIENT
    // ************************************************************

    private static void startClient(
            String host,
            int port
    ) throws Exception {
        Socket socket = new Socket(host, port);

        BufferedReader serverReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);

        Thread receiver = new Thread(() -> {
            try {
                String line;

                while ((line = serverReader.readLine()) != null) {
                    System.out.println("\nSERVER: " + line);
                }
            } catch (Exception e) {
                System.out.println("Verbindung beendet.");
            }
        });

        receiver.start();

        BufferedReader keyboard = new BufferedReader(new InputStreamReader(System.in));

        while (true) {
            String input = keyboard.readLine();
            writer.println(input);

            if (input.equalsIgnoreCase("stop")) {
                break;
            }
        }

        socket.close();
    }

    private static String readString () {
        boolean again = false;
        String input = null;
        do {
            // System.out.print("Input: ");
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
```

## Aufgabe 5
|__|‾‾‾‾|__|‾‾|____|‾‾|__|‾‾|__|‾‾‾‾|__

‾|__|‾|_|‾‾|__|‾‾|_|‾|__|‾‾|__|‾‾|__|‾|_|‾‾|
 0  1   1  0  1  0   0  1  0  1  0  1   1  0


