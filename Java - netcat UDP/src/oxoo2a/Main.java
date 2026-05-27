package oxoo2a;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class Main {

    private static void fatal ( String comment ) {
        System.out.println(comment);
        System.exit(-1);
    }

    // ************************************************************************
    // MAIN
    // ************************************************************************
    public static void main(String[] args) throws IOException {
        if (args.length != 2)
            fatal("Usage: \"<netcat> -l <port>\" or \"netcat <ip> <port>\"");

        int port = Integer.parseInt(args[1]);

        if (args[0].equalsIgnoreCase("-l"))
            listenAndTalk(port);
        else
            connectAndTalk(args[0],port);
    }

    private static final int packetSize = 4096;

    // ************************************************************************
    // listenAndTalk
    // ************************************************************************
    private static void listenAndTalk ( int port ) throws IOException  {

        DatagramSocket s = new DatagramSocket(port);

        Thread receiveThread = new Thread(() -> {
            try {
                byte[] buffer = new byte[packetSize];

                while (true) {

                    DatagramPacket p =
                            new DatagramPacket(buffer,buffer.length);

                    s.receive(p);

                    String line =
                            new String(buffer,0,p.getLength(),"UTF-8");

                    System.out.println(line);
                }
            }
            catch (IOException e) {
                System.out.println("IOException");
            }
        });

        receiveThread.start();

        String line;

        InetAddress address = null;
        int otherPort = 0;

        while (address == null) {
            byte[] buffer = new byte[packetSize];

            DatagramPacket p =
                    new DatagramPacket(buffer,buffer.length);

            s.receive(p);

            address = p.getAddress();
            otherPort = p.getPort();

            String firstMessage =
                    new String(buffer,0,p.getLength(),"UTF-8");

            System.out.println(firstMessage);
        }

        do {
            line = readString();

            byte[] buffer = line.getBytes("UTF-8");

            DatagramPacket p =
                    new DatagramPacket(
                            buffer,
                            buffer.length,
                            address,
                            otherPort);

            s.send(p);

        } while (!line.equalsIgnoreCase("stop"));

        s.close();
    }

    // ************************************************************************
    // connectAndTalk
    // ************************************************************************
    private static void connectAndTalk(String other_host, int other_port) throws IOException {

        InetAddress defaultAddress = InetAddress.getByName(other_host);
        DatagramSocket s = new DatagramSocket();

        // Empfangsthread (bleibt fast gleich)
        Thread receiveThread = new Thread(() -> {
            try {
                byte[] buffer = new byte[packetSize];

                while (true) {
                    DatagramPacket p = new DatagramPacket(buffer, buffer.length);
                    s.receive(p);

                    String line = new String(buffer, 0, p.getLength(), "UTF-8");
                    System.out.println("[RECV] " + line);
                }
            } catch (IOException e) {
                System.out.println("Receive stopped");
            }
        });

        receiveThread.start();

        String line;

        do {
            line = readString();

            if (line.startsWith("send ")) {

                String[] parts = line.split(" ", 4);

                if (parts.length < 4) {
                    System.out.println("Usage: send <ip> <port> <message>");
                    continue;
                }

                InetAddress target = InetAddress.getByName(parts[1]);
                int port = Integer.parseInt(parts[2]);
                String msg = parts[3];

                byte[] buffer = msg.getBytes("UTF-8");

                DatagramPacket p = new DatagramPacket(
                        buffer,
                        buffer.length,
                        target,
                        port
                );

                s.send(p);

            } else {
                System.out.println("Unknown command. Use: send <ip> <port> <msg>");
            }

        } while (!line.equalsIgnoreCase("stop"));

        s.close();
    }

    private static String readString () {

        BufferedReader br = null;

        boolean again = false;
        String input = null;

        do {
            try {
                if (br == null)
                    br = new BufferedReader(
                            new InputStreamReader(System.in));

                input = br.readLine();
            }
            catch (Exception e) {
                System.out.printf("Exception: %s\n",e.getMessage());
                again = true;
            }
        } while (again);

        return input;
    }
}
