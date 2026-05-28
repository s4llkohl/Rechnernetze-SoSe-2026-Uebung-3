package oxoo2a;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class Main {

    private static final int PACKET_SIZE = 4096;

    private static void fatal(String comment) {
        System.out.println(comment);
        System.exit(-1);
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            fatal("Usage: java oxoo2a.Main <local-port>");
        }

        int localPort = Integer.parseInt(args[0]);

        DatagramSocket socket = new DatagramSocket(localPort);

        System.out.println("UDP-Chat gestartet auf Port " + localPort);
        System.out.println("Befehl zum Senden:");
        System.out.println("send <Ziel-IP-Adresse> <Ziel-Port> <Nachricht>");
        System.out.println("Beispiel:");
        System.out.println("send 127.0.0.1 6001 hallo");
        System.out.println("Mit 'exit' wird das Programm beendet.");
        System.out.println();

        Thread receiverThread = new Thread(() -> receiveMessages(socket));
        receiverThread.start();

        sendMessages(socket);
    }

    private static void receiveMessages(DatagramSocket socket) {
        byte[] buffer = new byte[PACKET_SIZE];

        while (!socket.isClosed()) {
            try {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                String message = new String(
                        packet.getData(),
                        0,
                        packet.getLength(),
                        "UTF-8"
                );

                String senderIp = packet.getAddress().getHostAddress();
                int senderPort = packet.getPort();

                System.out.println();
                System.out.println("Nachricht empfangen!");
                System.out.println("Von: " + senderIp + ":" + senderPort);
                System.out.println("Inhalt: " + message);
                System.out.print("> ");
            } catch (IOException e) {
                if (!socket.isClosed()) {
                    System.out.println("Fehler beim Empfangen: " + e.getMessage());
                }
            }
        }
    }

    private static void sendMessages(DatagramSocket socket) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

        while (!socket.isClosed()) {
            System.out.print("> ");
            String input = reader.readLine();

            if (input == null) {
                continue;
            }

            if (input.equalsIgnoreCase("exit")) {
                socket.close();
                System.out.println("UDP-Chat beendet.");
                break;
            }

            if (!input.startsWith("send ")) {
                System.out.println("Ungültiger Befehl.");
                System.out.println("Richtig: send <Ziel-IP-Adresse> <Ziel-Port> <Nachricht>");
                continue;
            }

            String[] parts = input.split(" ", 4);

            if (parts.length < 4) {
                System.out.println("Ungültiger Befehl.");
                System.out.println("Richtig: send <Ziel-IP-Adresse> <Ziel-Port> <Nachricht>");
                continue;
            }

            String targetIp = parts[1];
            int targetPort;

            try {
                targetPort = Integer.parseInt(parts[2]);
            } catch (NumberFormatException e) {
                System.out.println("Der Ziel-Port muss eine Zahl sein.");
                continue;
            }

            String message = parts[3];

            InetAddress targetAddress = InetAddress.getByName(targetIp);
            byte[] data = message.getBytes("UTF-8");

            DatagramPacket packet = new DatagramPacket(
                    data,
                    data.length,
                    targetAddress,
                    targetPort
            );

            socket.send(packet);

            System.out.println("Nachricht gesendet an " + targetIp + ":" + targetPort);
        }
    }
}