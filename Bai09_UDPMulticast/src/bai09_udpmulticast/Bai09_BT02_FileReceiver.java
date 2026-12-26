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
 * BAI09-BT02 (Slide 18): May nhan tap tin trong nhom UDP Multicast.
 */
public class Bai09_BT02_FileReceiver {

    public static final String SAVE_DIR = "multicast_received_files";

    public static void main(String[] args) {
        String outputDirPath = (args.length > 0 && !args[0].isEmpty()) ? args[0] : SAVE_DIR;
        File saveDir = new File(outputDirPath);
        if (!saveDir.exists()) {
            saveDir.mkdirs();
        }

        try {
            InetAddress group = InetAddress.getByName(Bai09_BT02_FileSender.MULTICAST_GROUP);
            InetSocketAddress groupAddr = new InetSocketAddress(group, Bai09_BT02_FileSender.PORT);

            try (MulticastSocket socket = new MulticastSocket(Bai09_BT02_FileSender.PORT)) {
                socket.joinGroup(groupAddr, null);
                System.out.println("FileReceiver dang lang nghe nhom "
                        + Bai09_BT02_FileSender.MULTICAST_GROUP + ":" + Bai09_BT02_FileSender.PORT
                        + " (luu tai: " + saveDir.getAbsolutePath() + ")...");

                byte[] buf = new byte[Bai09_BT02_FileSender.CHUNK_SIZE + 1024];
                FileOutputStream fos = null;
                File currentFile = null;
                int expectedPackets = 0;
                int receivedPackets = 0;

                while (true) {
                    DatagramPacket packet = new DatagramPacket(buf, buf.length);
                    socket.receive(packet);

                    try (DataInputStream dis = new DataInputStream(
                            new ByteArrayInputStream(packet.getData(), 0, packet.getLength()))) {
                        byte type = dis.readByte();
                        if (type == Bai09_BT02_FileSender.TYPE_START) {
                            if (fos != null) {
                                fos.close();
                            }
                            String fileName = new File(dis.readUTF()).getName();
                            long fileSize = dis.readLong();
                            expectedPackets = dis.readInt();
                            receivedPackets = 0;
                            currentFile = new File(saveDir, fileName);
                            fos = new FileOutputStream(currentFile);
                            System.out.printf("[Receiver] Bat dau nhan '%s' (%d bytes, %d goi)...%n",
                                    fileName, fileSize, expectedPackets);
                        } else if (type == Bai09_BT02_FileSender.TYPE_DATA && fos != null) {
                            dis.readInt(); // seq
                            int len = dis.readInt();
                            byte[] chunk = new byte[len];
                            dis.readFully(chunk);
                            fos.write(chunk);
                            receivedPackets++;
                        } else if (type == Bai09_BT02_FileSender.TYPE_END && fos != null) {
                            fos.flush();
                            fos.close();
                            fos = null;
                            System.out.printf("[Receiver] Hoan tat nhan '%s' (%d/%d goi, %d bytes)%n",
                                    currentFile.getName(), receivedPackets, expectedPackets, currentFile.length());
                            break;
                        }
                    }
                }
                socket.leaveGroup(groupAddr, null);
            }
        } catch (IOException e) {
            System.out.println("Loi nhan file Multicast: " + e.getMessage());
        }
    }
}
