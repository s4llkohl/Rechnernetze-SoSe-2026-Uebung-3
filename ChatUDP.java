package oxoo2a;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;


public class ChatUDP {

    private static final int packetSize = 4096;
    private static DatagramSocket s;

    public static void main(String[] args) throws IOException {
        if (args.length != 3) {
            System.out.println("Usage: ChatUDP <own-port> <target-ip> <target-port>");
            System.exit(-1);
        }
        s = new DatagramSocket(Integer.parseInt(args[0]));


        new Thread(() -> listenAndPrint()).start();


        connectAndTalk(args[1], Integer.parseInt(args[2]));
        s.close();
    }


    private static void listenAndPrint() {
        byte[] buffer = new byte[packetSize];
        while (true) {
            try {
                DatagramPacket p = new DatagramPacket(buffer, buffer.length);
                s.receive(p);
                String line = new String(buffer, 0, p.getLength(), "UTF-8");
                System.out.println("\n[" + p.getAddress().getHostAddress() + "]: " + line);
            } catch (IOException e) { break; }
        }
    }


    private static void connectAndTalk(String other_host, int other_port) throws IOException {
        InetAddress other_address = InetAddress.getByName(other_host);
        String line;
        do {
            line = readString();
            byte[] buffer = line.getBytes("UTF-8");
            s.send(new DatagramPacket(buffer, buffer.length, other_address, other_port));
        } while (!line.equalsIgnoreCase("stop"));
    }

    private static BufferedReader br = null;
    private static String readString() {
        try {
            if (br == null) br = new BufferedReader(new InputStreamReader(System.in));
            return br.readLine();
        } catch (Exception e) { return "stop"; }
    }
}
