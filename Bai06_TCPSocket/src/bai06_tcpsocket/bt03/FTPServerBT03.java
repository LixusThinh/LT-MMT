package bai06_tcpsocket.bt03;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * BAI06-BT03: Server nhan file tu Client qua TCP Socket va ghi vao thu muc luu tru.
 */
public class FTPServerBT03 {

    public static final int PORT = 9003;
    public static final String SAVE_DIR = "server_uploads_bt03";

    public static void main(String[] args) {
        File dir = new File(SAVE_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        System.out.println("FTPServerBT03 dang lang nghe tai cong " + PORT
                + " (thu muc luu: " + dir.getAbsolutePath() + ")...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                try (Socket socket = serverSocket.accept();
                     DataInputStream dis = new DataInputStream(socket.getInputStream());
                     DataOutputStream dos = new DataOutputStream(socket.getOutputStream())) {

                    String fileName = new File(dis.readUTF()).getName();
                    long fileSize = dis.readLong();
                    File outFile = new File(dir, fileName);

                    System.out.println("[Server] Dang nhan file '" + fileName + "' (" + fileSize + " bytes)...");

                    try (FileOutputStream fos = new FileOutputStream(outFile)) {
                        byte[] buffer = new byte[8192];
                        long remaining = fileSize;
                        while (remaining > 0) {
                            int toRead = (int) Math.min(buffer.length, remaining);
                            int read = dis.read(buffer, 0, toRead);
                            if (read == -1) {
                                break;
                            }
                            fos.write(buffer, 0, read);
                            remaining -= read;
                        }
                    }

                    System.out.println("[Server] Da luu file thanh cong tai: " + outFile.getAbsolutePath());
                    dos.writeUTF("OK: Server da nhan file " + fileName + " (" + outFile.length() + " bytes)");
                    dos.flush();
                } catch (IOException e) {
                    System.out.println("[Server] Loi xu ly client: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Khong the khoi dong server: " + e.getMessage());
        }
    }
}
