package bai09_udpmulticast;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.util.Scanner;

/**
 * BAI09-BT02 (Slide 18): Gui mot tap tin cho mot nhom may tren mang qua UDP Multicast.
 */
public class Bai09_BT02_FileSender {

    public static final String MULTICAST_GROUP = "230.0.0.2";
    public static final int PORT = 4447;
    public static final int CHUNK_SIZE = 32 * 1024;
    public static final byte TYPE_START = 1;
    public static final byte TYPE_DATA = 2;
    public static final byte TYPE_END = 3;

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            System.out.print("Nhap duong dan tap tin can gui toi nhom Multicast: ");
            String filePath = sc.nextLine().trim();
            File file = new File(filePath);
            if (!file.exists() || !file.isFile()) {
                System.out.println("File khong ton tai: " + filePath);
                return;
            }

            InetAddress group = InetAddress.getByName(MULTICAST_GROUP);
            long fileSize = file.length();
            int totalPackets = (int) ((fileSize + CHUNK_SIZE - 1) / CHUNK_SIZE);

            try (MulticastSocket socket = new MulticastSocket();
                 FileInputStream fis = new FileInputStream(file)) {
                socket.setTimeToLive(1);

                // 1. Gui goi START (ten file, kich thuoc, tong so goi)
                ByteArrayOutputStream startBaos = new ByteArrayOutputStream();
                try (DataOutputStream dos = new DataOutputStream(startBaos)) {
                    dos.writeByte(TYPE_START);
                    dos.writeUTF(file.getName());
                    dos.writeLong(fileSize);
                    dos.writeInt(totalPackets);
                }
                byte[] startBytes = startBaos.toByteArray();
                socket.send(new DatagramPacket(startBytes, startBytes.length, group, PORT));
                Thread.sleep(50);

                // 2. Gui cac goi DATA
                byte[] fileBuf = new byte[CHUNK_SIZE];
                int seq = 0;
                int read;
                while ((read = fis.read(fileBuf)) != -1) {
                    ByteArrayOutputStream dataBaos = new ByteArrayOutputStream(read + 9);
                    try (DataOutputStream dos = new DataOutputStream(dataBaos)) {
                        dos.writeByte(TYPE_DATA);
                        dos.writeInt(seq);
                        dos.writeInt(read);
                        dos.write(fileBuf, 0, read);
                    }
                    byte[] pktBytes = dataBaos.toByteArray();
                    socket.send(new DatagramPacket(pktBytes, pktBytes.length, group, PORT));
                    seq++;
                    Thread.sleep(2);
                }

                // 3. Gui goi END
                byte[] endBytes = new byte[]{TYPE_END};
                socket.send(new DatagramPacket(endBytes, endBytes.length, group, PORT));

                System.out.printf("Da gui file '%s' (%d bytes, %d goi) den nhom %s:%d%n",
                        file.getName(), fileSize, seq, MULTICAST_GROUP, PORT);
            }
        } catch (IOException | InterruptedException e) {
            System.out.println("Loi gui file Multicast: " + e.getMessage());
        }
    }
}
