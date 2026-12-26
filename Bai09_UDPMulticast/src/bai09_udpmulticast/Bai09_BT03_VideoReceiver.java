package bai09_udpmulticast;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;

/**
 * BAI09-BT03 (Slide 18): May nhan tap tin video tu nhom UDP Multicast.
 */
public class Bai09_BT03_VideoReceiver {

    public static final String SAVE_DIR = "multicast_received_videos";

    public static void main(String[] args) {
        String outputDirPath = (args.length > 0 && !args[0].isEmpty()) ? args[0] : SAVE_DIR;
        File saveDir = new File(outputDirPath);
        if (!saveDir.exists()) {
            saveDir.mkdirs();
        }

        try {
            InetAddress group = InetAddress.getByName(Bai09_BT03_VideoSender.MULTICAST_GROUP);
            InetSocketAddress groupAddr = new InetSocketAddress(group, Bai09_BT03_VideoSender.PORT);

            try (MulticastSocket socket = new MulticastSocket(Bai09_BT03_VideoSender.PORT)) {
                socket.joinGroup(groupAddr, null);
                System.out.println("VideoReceiver dang cho video tai nhom "
                        + Bai09_BT03_VideoSender.MULTICAST_GROUP + ":" + Bai09_BT03_VideoSender.PORT + "...");

                byte[] buf = new byte[Bai09_BT03_VideoSender.CHUNK_SIZE + 1024];
                FileOutputStream fos = null;
                File outFile = null;
                int expectedPackets = 0;
                int receivedPackets = 0;

                while (true) {
                    DatagramPacket packet = new DatagramPacket(buf, buf.length);
                    socket.receive(packet);

                    try (DataInputStream dis = new DataInputStream(
                            new ByteArrayInputStream(packet.getData(), 0, packet.getLength()))) {
                        byte type = dis.readByte();
                        if (type == Bai09_BT03_VideoSender.TYPE_START) {
                            if (fos != null) {
                                fos.close();
                            }
                            String name = new File(dis.readUTF()).getName();
                            long fileSize = dis.readLong();
                            expectedPackets = dis.readInt();
                            receivedPackets = 0;
                            outFile = new File(saveDir, name);
                            fos = new FileOutputStream(outFile);
                            System.out.printf("[VideoReceiver] Dang nhan '%s' (%.2f MB, %d goi)...%n",
                                    name, fileSize / (1024.0 * 1024.0), expectedPackets);
                        } else if (type == Bai09_BT03_VideoSender.TYPE_DATA && fos != null) {
                            dis.readInt(); // seq
                            int len = dis.readInt();
                            byte[] chunk = new byte[len];
                            dis.readFully(chunk);
                            fos.write(chunk);
                            receivedPackets++;
                        } else if (type == Bai09_BT03_VideoSender.TYPE_END && fos != null) {
                            fos.flush();
                            fos.close();
                            fos = null;
                            System.out.printf("[VideoReceiver] Da luu video '%s' (%d/%d goi, %d bytes)%n",
                                    outFile.getAbsolutePath(), receivedPackets, expectedPackets, outFile.length());
                            break;
                        }
                    }
                }
                socket.leaveGroup(groupAddr, null);
            }
        } catch (IOException e) {
            System.out.println("Loi nhan video Multicast: " + e.getMessage());
        }
    }
}
