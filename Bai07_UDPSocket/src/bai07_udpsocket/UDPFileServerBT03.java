package bai07_udpsocket;

import java.io.File;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

/**
 * BAI07-BT03: UDP Server ho tro LIST, UPLOAD va DOWNLOAD file (chia goi 32KB + FileInfo).
 */
public class UDPFileServerBT03 {

    public static final int PORT = 9877;
    public static final String ROOT_DIR = "udp_server_bt03";

    public static void main(String[] args) {
        File rootDir = new File(ROOT_DIR);
        if (!rootDir.exists()) {
            rootDir.mkdirs();
        }

        System.out.println("UDPFileServerBT03 dang chay tai cong " + PORT
                + " (thu muc luu: " + rootDir.getAbsolutePath() + ")...");

        try (DatagramSocket serverSocket = new DatagramSocket(PORT)) {
            byte[] cmdBuf = new byte[4096];
            while (true) {
                try {
                    DatagramPacket cmdPacket = new DatagramPacket(cmdBuf, cmdBuf.length);
                    serverSocket.receive(cmdPacket);

                    String cmdLine = new String(cmdPacket.getData(), 0, cmdPacket.getLength(), StandardCharsets.UTF_8).trim();
                    InetAddress clientAddr = cmdPacket.getAddress();
                    int clientPort = cmdPacket.getPort();

                    if ("LIST".equalsIgnoreCase(cmdLine)) {
                        handleList(serverSocket, rootDir, clientAddr, clientPort);
                    } else if ("UPLOAD".equalsIgnoreCase(cmdLine)) {
                        UDPFileTransfer.sendAck(serverSocket, clientAddr, clientPort);
                        File saved = UDPFileTransfer.receiveFile(serverSocket, rootDir, null);
                        System.out.println("[Server-BT03] Da nhan UPLOAD: " + saved.getName()
                                + " (" + saved.length() + " bytes)");
                    } else if (cmdLine.toUpperCase().startsWith("DOWNLOAD ")) {
                        String fileName = new File(cmdLine.substring("DOWNLOAD ".length()).trim()).getName();
                        handleDownload(serverSocket, rootDir, fileName, clientAddr, clientPort);
                    }
                } catch (Exception e) {
                    System.out.println("[Server-BT03] Loi xu ly yeu cau: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Khong the mo UDPFileServerBT03: " + e.getMessage());
        }
    }

    private static void handleList(DatagramSocket socket, File rootDir, InetAddress addr, int port) throws IOException {
        File[] files = rootDir.listFiles(File::isFile);
        StringBuilder sb = new StringBuilder();
        if (files != null) {
            for (File f : files) {
                if (sb.length() > 0) {
                    sb.append('\n');
                }
                sb.append(f.getName());
            }
        }
        byte[] data = sb.toString().getBytes(StandardCharsets.UTF_8);
        socket.send(new DatagramPacket(data, data.length, addr, port));
    }

    private static void handleDownload(DatagramSocket socket, File rootDir, String fileName,
                                       InetAddress addr, int port) throws IOException {
        File target = new File(rootDir, fileName);
        if (!target.exists() || !target.isFile()) {
            FileInfo err = new FileInfo();
            err.setFilename(fileName);
            err.setStatus("FILE_NOT_FOUND");
            byte[] errBytes = UDPFileTransfer.serializeFileInfo(err);
            socket.send(new DatagramPacket(errBytes, errBytes.length, addr, port));
            return;
        }
        System.out.println("[Server-BT03] Dang gui DOWNLOAD: " + target.getName()
                + " (" + target.length() + " bytes)");
        UDPFileTransfer.sendFile(socket, addr, port, target, "", null);
        System.out.println("[Server-BT03] Hoan tat gui DOWNLOAD: " + target.getName());
    }
}
