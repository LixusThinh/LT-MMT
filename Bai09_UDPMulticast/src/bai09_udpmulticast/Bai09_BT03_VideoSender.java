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
 * BAI09-BT03 (Slide 18): Gui tap tin video (MP4/AVI/MKV...) cho mot nhom may tren mang qua UDP Multicast.
 */
public class Bai09_BT03_VideoSender {

    public static final String MULTICAST_GROUP = "230.0.0.3";
    public static final int PORT = 4448;
    public static final int CHUNK_SIZE = 48 * 1024; // 48KB moi goi video
    public static final byte TYPE_START = 1;
    public static final byte TYPE_DATA = 2;
    public static final byte TYPE_END = 3;

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            System.out.print("Nhap duong dan file video can gui (VD: sample.mp4): ");
            String videoPath = sc.nextLine().trim();
            File videoFile = new File(videoPath);
            if (!videoFile.exists() || !videoFile.isFile()) {
                System.out.println("Khong tim thay file video: " + videoPath);
                return;
            }

            InetAddress group = InetAddress.getByName(MULTICAST_GROUP);
            long fileSize = videoFile.length();
            int totalPackets = (int) ((fileSize + CHUNK_SIZE - 1) / CHUNK_SIZE);

            try (MulticastSocket socket = new MulticastSocket();
                 FileInputStream fis = new FileInputStream(videoFile)) {
                socket.setTimeToLive(1);

                long startMs = System.currentTimeMillis();

                // Goi START
                ByteArrayOutputStream startBaos = new ByteArrayOutputStream();
                try (DataOutputStream dos = new DataOutputStream(startBaos)) {
                    dos.writeByte(TYPE_START);
                    dos.writeUTF(videoFile.getName());
                    dos.writeLong(fileSize);
                    dos.writeInt(totalPackets);
                }
                byte[] startBytes = startBaos.toByteArray();
                socket.send(new DatagramPacket(startBytes, startBytes.length, group, PORT));
                Thread.sleep(50);

                // Cac goi DATA
                byte[] buf = new byte[CHUNK_SIZE];
                int seq = 0;
                int read;
                while ((read = fis.read(buf)) != -1) {
                    ByteArrayOutputStream dataBaos = new ByteArrayOutputStream(read + 9);
                    try (DataOutputStream dos = new DataOutputStream(dataBaos)) {
                        dos.writeByte(TYPE_DATA);
                        dos.writeInt(seq);
                        dos.writeInt(read);
                        dos.write(buf, 0, read);
                    }
                    byte[] pkt = dataBaos.toByteArray();
                    socket.send(new DatagramPacket(pkt, pkt.length, group, PORT));
                    seq++;
                    if (totalPackets > 0 && (seq % 20 == 0 || seq == totalPackets)) {
                        int percent = (int) ((seq * 100L) / totalPackets);
                        System.out.print("\rDang gui video: " + percent + "% (" + seq + "/" + totalPackets + " goi)");
                    }
                    Thread.sleep(2);
                }

                // Goi END
                byte[] endBytes = new byte[]{TYPE_END};
                socket.send(new DatagramPacket(endBytes, endBytes.length, group, PORT));

                double seconds = Math.max(0.001, (System.currentTimeMillis() - startMs) / 1000.0);
                double mbps = (fileSize / (1024.0 * 1024.0)) / seconds;
                System.out.printf("%nHoan tat gui video '%s' (%.2f MB) trong %.2fs (%.2f MB/s)%n",
                        videoFile.getName(), fileSize / (1024.0 * 1024.0), seconds, mbps);
            }
        } catch (IOException | InterruptedException e) {
            System.out.println("Loi gui video Multicast: " + e.getMessage());
        }
    }
}
