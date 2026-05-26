package oxoo2a;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class nc_udp {

    private static final int PACKET_SIZE = 4096;
    private static BufferedReader br = null;

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            System.out.println("Usage: java UdpChatDynamic <eigener-port>");
            System.exit(-1);
        }

        int localPort = Integer.parseInt(args[0]);
        DatagramSocket socket = new DatagramSocket(localPort);

        // Empfangsthread
        Thread receiveThread = new Thread(() -> {
            try {
                byte[] buffer = new byte[PACKET_SIZE];
                while (true) {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    socket.receive(packet);
                    String msg = new String(packet.getData(), 0, packet.getLength(), "UTF-8");
                    System.out.println("\n[Empfangen von " + packet.getAddress().getHostAddress()
                            + ":" + packet.getPort() + "]: " + msg);
                }
            } catch (IOException e) {
                System.out.println("Empfangsthread beendet.");
            }
        });
        receiveThread.setDaemon(true);
        receiveThread.start();

        System.out.println("Dynamischer UDP Chat gestartet auf Port " + localPort);
        System.out.println("Befehlsformat: send <IP> <Port> <Nachricht>");
        System.out.println("Tippe 'stop' zum Beenden.");

        while (true) {
            String line = readString();
            if (line == null || line.equalsIgnoreCase("stop")) {
                break;
            }

            if (line.startsWith("send ")) {
                try {
                    String[] parts = line.split(" ", 4);

                    if (parts.length < 4) {
                        System.out.println("Fehler: Unvollständiger Befehl! Format: send <IP> <Port> <Nachricht>");
                        continue;
                    }

                    String targetHost = parts[1];
                    int targetPort = Integer.parseInt(parts[2]);
                    String messageToSend = parts[3];

                    InetAddress targetAddress = InetAddress.getByName(targetHost);
                    byte[] sendBuffer = messageToSend.getBytes("UTF-8");
                    DatagramPacket packet = new DatagramPacket(sendBuffer, sendBuffer.length, targetAddress, targetPort);

                    socket.send(packet);
                    System.out.println("[Gesendet an " + targetHost + ":" + targetPort + "]");

                } catch (Exception e) {
                    System.out.println("Fehler beim Verarbeiten des Sendevorgangs: " + e.getMessage());
                }
            } else {
                System.out.println("Unbekannter Befehl. Bitte nutzen Sie: send <IP> <Port> <Nachricht>");
            }
        }

        socket.close();
        System.out.println("Chat beendet.");
    }

    private static String readString() {
        try {
            if (br == null)
                br = new BufferedReader(new InputStreamReader(System.in));
            return br.readLine();
        } catch (Exception e) {
            return null;
        }
    }
}