package oxoo2a;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.HashMap;


public class MultiChatUDP {

    private static final int packetSize = 4096;
    private static DatagramSocket s;
    private static final HashMap<String, String[]> contacts = new HashMap<>();

    public static void main(String[] args) throws IOException {
        if (args.length != 1) { System.out.println("Usage: MultiChatUDP <own-port>"); System.exit(-1); }
        s = new DatagramSocket(Integer.parseInt(args[0]));
        System.out.println("Lausche auf Port " + args[0] + " | Kommandos: send <IP> <Port> <Msg> | alias <Name> <IP> <Port> | @<Name> <Msg> | stop");

        new Thread(() -> { byte[] buf = new byte[packetSize];
            while (true) { try {
                DatagramPacket p = new DatagramPacket(buf, buf.length);
                s.receive(p);
                System.out.println("\n[" + p.getAddress().getHostAddress() + ":" + p.getPort() + "]: " + new String(buf, 0, p.getLength(), "UTF-8"));
            } catch (IOException e) { break; } }
        }).start();


        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String input;
        while ((input = br.readLine()) != null) {
            String[] parts = input.trim().split("\\s+", 4);
            if (parts[0].equalsIgnoreCase("stop")) break;
            else if (parts[0].equalsIgnoreCase("send") && parts.length == 4)
                send(parts[1], Integer.parseInt(parts[2]), parts[3]);
            else if (parts[0].equalsIgnoreCase("alias") && parts.length == 4)
            { contacts.put(parts[1], new String[]{parts[2], parts[3]}); System.out.println("Gespeichert: " + parts[1]); }
            else if (parts[0].startsWith("@")) {
                String[] addr = contacts.get(parts[0].substring(1));
                if (addr != null) send(addr[0], Integer.parseInt(addr[1]), parts.length > 1 ? parts[1] : "");
                else System.out.println("Unbekannt: " + parts[0]);
            } else System.out.println("Unbekanntes Kommando");
        }
        s.close();
    }

    private static void send(String ip, int port, String msg) throws IOException {
        byte[] data = msg.getBytes("UTF-8");
        s.send(new DatagramPacket(data, data.length, InetAddress.getByName(ip), port));
        System.out.println("→ [" + ip + ":" + port + "]: " + msg);
    }
}
