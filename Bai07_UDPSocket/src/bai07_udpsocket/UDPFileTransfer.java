package bai07_udpsocket;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.function.IntConsumer;

/**
 * Lop tien ich chia nho va truyen/nhan file qua UDP (moi goi 32KB + ACK).
 */
public final class UDPFileTransfer {

    public static final int PIECE_SIZE = 32 * 1024; // 32KB theo huong dan Slide 25
    private static final byte[] ACK_BYTES = "ACK".getBytes(StandardCharsets.UTF_8);

    private UDPFileTransfer() {
    }

    public static byte[] serializeFileInfo(FileInfo info) throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(info);
            oos.flush();
            return baos.toByteArray();
        }
    }

    public static FileInfo deserializeFileInfo(byte[] data, int length) throws IOException, ClassNotFoundException {
        try (ByteArrayInputStream bais = new ByteArrayInputStream(data, 0, length);
             ObjectInputStream ois = new ObjectInputStream(bais)) {
            return (FileInfo) ois.readObject();
        }
    }

    public static FileInfo createFileInfo(File file, String destinationDir) {
        long fileLength = file.length();
        int pieces = (int) (fileLength / PIECE_SIZE);
        int lastByteLength = (int) (fileLength % PIECE_SIZE);
        if (lastByteLength > 0) {
            pieces++;
        } else if (fileLength > 0) {
            lastByteLength = PIECE_SIZE;
        }

        FileInfo info = new FileInfo();
        info.setFilename(file.getName());
        info.setSourceDirectory(file.getParent());
        info.setDestinationDirectory(destinationDir);
        info.setFileSize(fileLength);
        info.setPiecesOfFile(pieces);
        info.setLastByteLength(lastByteLength);
        info.setStatus("OK");
        return info;
    }

    public static void sendFile(DatagramSocket socket, InetAddress targetAddr, int targetPort,
                                File file, String destinationDir, IntConsumer progressPercent) throws IOException {
        FileInfo info = createFileInfo(file, destinationDir);
        byte[] infoBytes = serializeFileInfo(info);

        // 1. Gui thong tin FileInfo truoc va cho ACK
        socket.send(new DatagramPacket(infoBytes, infoBytes.length, targetAddr, targetPort));
        waitForAck(socket);

        // 2. Gui lan luot tung manh 32KB
        try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(file))) {
            byte[] buffer = new byte[PIECE_SIZE];
            for (int i = 0; i < info.getPiecesOfFile(); i++) {
                int chunkSize = (i == info.getPiecesOfFile() - 1) ? info.getLastByteLength() : PIECE_SIZE;
                int offset = 0;
                while (offset < chunkSize) {
                    int read = bis.read(buffer, offset, chunkSize - offset);
                    if (read == -1) {
                        break;
                    }
                    offset += read;
                }
                socket.send(new DatagramPacket(buffer, offset, targetAddr, targetPort));
                waitForAck(socket);

                if (progressPercent != null && info.getPiecesOfFile() > 0) {
                    progressPercent.accept((int) (((i + 1) * 100L) / info.getPiecesOfFile()));
                }
            }
        }
    }

    public static File receiveFile(DatagramSocket socket, File saveDir, IntConsumer progressPercent)
            throws IOException, ClassNotFoundException {
        if (!saveDir.exists()) {
            saveDir.mkdirs();
        }

        // 1. Nhan FileInfo
        byte[] infoBuf = new byte[64 * 1024];
        DatagramPacket infoPacket = new DatagramPacket(infoBuf, infoBuf.length);
        socket.receive(infoPacket);
        FileInfo info = deserializeFileInfo(infoPacket.getData(), infoPacket.getLength());
        sendAck(socket, infoPacket.getAddress(), infoPacket.getPort());

        if (!"OK".equals(info.getStatus())) {
            throw new IOException("Loi tu ben gui: " + info.getStatus());
        }

        // 2. Nhan tung manh 32KB va ghep lai thanh file
        File outFile = new File(saveDir, new File(info.getFilename()).getName());
        try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(outFile))) {
            byte[] chunkBuf = new byte[PIECE_SIZE + 1024];
            for (int i = 0; i < info.getPiecesOfFile(); i++) {
                DatagramPacket chunkPacket = new DatagramPacket(chunkBuf, chunkBuf.length);
                socket.receive(chunkPacket);
                bos.write(chunkPacket.getData(), 0, chunkPacket.getLength());
                sendAck(socket, chunkPacket.getAddress(), chunkPacket.getPort());

                if (progressPercent != null && info.getPiecesOfFile() > 0) {
                    progressPercent.accept((int) (((i + 1) * 100L) / info.getPiecesOfFile()));
                }
            }
            bos.flush();
        }
        return outFile;
    }

    public static void sendAck(DatagramSocket socket, InetAddress addr, int port) throws IOException {
        socket.send(new DatagramPacket(ACK_BYTES, ACK_BYTES.length, addr, port));
    }

    public static void waitForAck(DatagramSocket socket) throws IOException {
        byte[] buf = new byte[16];
        DatagramPacket ack = new DatagramPacket(buf, buf.length);
        socket.receive(ack);
    }
}
