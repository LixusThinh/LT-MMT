package bai09_udpmulticast;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.UUID;

/**
 * BAI09-BT01 (Slide 18): Chuong trinh chat nhom su dung UDP Multicast.
 * Cho phep user nhap ten khi tham gia nhom; tin nhan tu 1 user duoc gui den cac user con lai.
 */
public class Bai09_BT01_MulticastChat {

    public static final String MULTICAST_GROUP = "230.0.0.1";
    public static final int PORT = 4446;

    public static void main(String[] args) {
        String clientId = UUID.randomUUID().toString().substring(0, 8);

        try (Scanner sc = new Scanner(System.in)) {
            System.out.print("Nhap ten cua ban de tham gia nhom chat: ");
            String username = sc.nextLine().trim();
            if (username.isEmpty()) {
                username = "User-" + clientId;
            }

            InetAddress group = InetAddress.getByName(MULTICAST_GROUP);
            InetSocketAddress groupAddr = new InetSocketAddress(group, PORT);

            try (MulticastSocket socket = new MulticastSocket(PORT)) {
                socket.setTimeToLive(1);
                socket.joinGroup(groupAddr, null);

                final boolean[] running = {true};
                final String myPrefix = "[" + clientId + "]";

                Thread receiver = new Thread(() -> {
                    byte[] buffer = new byte[4096];
                    while (running[0]) {
                        try {
                            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                            socket.receive(packet);
                            String raw = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8);
                            if (raw.startsWith(myPrefix)) {
                                continue; // Bo qua tin nhan cua chinh minh
                            }
                            int sep = raw.indexOf(']');
                            String display = (sep >= 0 && sep + 1 < raw.length()) ? raw.substring(sep + 1) : raw;
                            System.out.println("\n" + display);
                            System.out.print("> ");
                        } catch (IOException e) {
                            if (running[0]) {
                                System.out.println("Loi nhan tin nhan: " + e.getMessage());
                            }
                        }
                    }
                }, "MulticastChatReceiver");
                receiver.setDaemon(true);
                receiver.start();

                sendPacket(socket, group, PORT, myPrefix + "*** " + username + " da tham gia phong chat ***");
                System.out.println("Da tham gia nhom " + MULTICAST_GROUP + ":" + PORT
                        + ". Go tin nhan va nhan Enter (go '/quit' de thoat).");

                while (true) {
                    System.out.print("> ");
                    if (!sc.hasNextLine()) {
                        break;
                    }
                    String text = sc.nextLine();
                    if ("/quit".equalsIgnoreCase(text.trim())) {
                        sendPacket(socket, group, PORT, myPrefix + "*** " + username + " da roi phong chat ***");
                        break;
                    }
                    if (!text.trim().isEmpty()) {
                        sendPacket(socket, group, PORT, myPrefix + username + ": " + text);
                    }
                }

                running[0] = false;
                socket.leaveGroup(groupAddr, null);
                System.out.println("Da roi nhom chat.");
            }
        } catch (IOException e) {
            System.out.println("Loi Multicast Chat: " + e.getMessage());
        }
    }

    private static void sendPacket(MulticastSocket socket, InetAddress group, int port, String msg) throws IOException {
        byte[] data = msg.getBytes(StandardCharsets.UTF_8);
        socket.send(new DatagramPacket(data, data.length, group, port));
    }
}
