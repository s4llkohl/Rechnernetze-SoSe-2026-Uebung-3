package oxoo2a;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class aufgabe2 {

    private static final int packetSize = 4096;

    private static void fatal(String comment) {
        System.out.println(comment);
        System.exit(-1);
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            fatal("Usage: java Main <local-port>");
        }

        int localPort = Integer.parseInt(args[0]);
        chat(localPort);
    }

    private static void chat(int localPort) throws IOException {
        DatagramSocket socket = new DatagramSocket(localPort);

        Thread receiver = new Thread(() -> {
            byte[] buffer = new byte[packetSize];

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

                    System.out.println(
                            packet.getAddress().getHostAddress()
                                    + ":" + packet.getPort()
                                    + " -> " + message
                    );

                } catch (IOException e) {
                    if (!socket.isClosed()) {
                        System.out.println("Fehler beim Empfangen: " + e.getMessage());
                    }
                    break;
                }
            }
        });

        receiver.start();

        while (true) {
            String line = readString();

            if (line == null || line.equalsIgnoreCase("stop")) {
                socket.close();
                break;
            }

            String[] parts = line.split(" ", 4);

            if (parts.length != 4 || !parts[0].equalsIgnoreCase("send")) {
                System.out.println("Benutzung: send <Ziel-IP-Adresse> <Ziel-Port> <Nachricht>");
                continue;
            }

            String targetIp = parts[1];
            int targetPort = Integer.parseInt(parts[2]);
            String message = parts[3];

            byte[] data = message.getBytes("UTF-8");

            DatagramPacket packet = new DatagramPacket(
                    data,
                    data.length,
                    InetAddress.getByName(targetIp),
                    targetPort
            );

            socket.send(packet);
        }
    }

    private static String readString() {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        try {
            return br.readLine();
        } catch (Exception e) {
            System.out.printf("Exception: %s\n", e.getMessage());
            return null;
        }
    }
}