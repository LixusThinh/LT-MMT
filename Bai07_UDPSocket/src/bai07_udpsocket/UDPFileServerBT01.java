package bai07_udpsocket;

import java.io.File;
import java.io.IOException;
import java.net.DatagramSocket;

/**
 * BAI07-BT01 & BT02: UDP Server lang nghe va nhan file chia nho 32KB tu Client.
 */
public class UDPFileServerBT01 {

    public static final int PORT = 9876;
    public static final String SAVE_DIR = "udp_server_files";

    public static void main(String[] args) {
        File saveDir = new File(SAVE_DIR);
        if (!saveDir.exists()) {
            saveDir.mkdirs();
        }

        System.out.println("UDPFileServerBT01 dang lang nghe tai cong " + PORT
                + " (thu muc luu: " + saveDir.getAbsolutePath() + ")...");

        try (DatagramSocket serverSocket = new DatagramSocket(PORT)) {
            while (true) {
                try {
                    File received = UDPFileTransfer.receiveFile(serverSocket, saveDir, null);
                    System.out.println("[UDP-Server] Da nhan file thanh cong: "
                            + received.getName() + " (" + received.length() + " bytes)");
                } catch (IOException | ClassNotFoundException e) {
                    System.out.println("[UDP-Server] Loi nhan file: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Khong the mo UDP Server: " + e.getMessage());
        }
    }
}
