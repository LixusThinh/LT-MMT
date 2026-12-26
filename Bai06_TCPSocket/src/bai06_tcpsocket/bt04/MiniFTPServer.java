package bai06_tcpsocket.bt04;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * BAI06-BT04 (Nang cao - Slide 34): Mo phong kien truc FTP tach biet Control Connection (PI) va Data Connection (DTP).
 * Ho tro cac lenh: USER, PASS, LIST, STOR (upload), RETR (download), QUIT.
 */
public class MiniFTPServer {

    public static final int CONTROL_PORT = 2121;
    public static final String ROOT_DIR = "ftp_server_root";
    private static final String DEFAULT_USER = "admin";
    private static final String DEFAULT_PASS = "123456";

    public static void main(String[] args) {
        File root = new File(ROOT_DIR);
        if (!root.exists()) {
            root.mkdirs();
        }
        System.out.println("MiniFTPServer (PI) dang chay tren cong " + CONTROL_PORT
                + " | Thu muc goc: " + root.getAbsolutePath());
        System.out.println("Tai khoan mac dinh: USER=" + DEFAULT_USER + ", PASS=" + DEFAULT_PASS);

        try (ServerSocket controlServer = new ServerSocket(CONTROL_PORT)) {
            while (true) {
                Socket controlSocket = controlServer.accept();
                System.out.println("[PI-Server] Client ket noi tu " + controlSocket.getRemoteSocketAddress());
                new Thread(new ControlHandler(controlSocket, root)).start();
            }
        } catch (IOException e) {
            System.out.println("Loi MiniFTPServer: " + e.getMessage());
        }
    }

    /**
     * PI Server: Xu ly kenh dieu khien (Control Connection) va mo kenh du lieu (DTP) khi can.
     */
    private static class ControlHandler implements Runnable {

        private final Socket controlSocket;
        private final File rootDir;

        ControlHandler(Socket controlSocket, File rootDir) {
            this.controlSocket = controlSocket;
            this.rootDir = rootDir;
        }

        @Override
        public void run() {
            try (Socket socket = this.controlSocket;
                 BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                 PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {

                out.println("220 MiniFTP Server Ready");

                String currentUser = null;
                boolean authenticated = false;

                String line;
                while ((line = in.readLine()) != null) {
                    String trimmed = line.trim();
                    if (trimmed.isEmpty()) {
                        continue;
                    }
                    String[] parts = trimmed.split("\\s+", 2);
                    String cmd = parts[0].toUpperCase();
                    String arg = parts.length > 1 ? parts[1].trim() : "";

                    switch (cmd) {
                        case "USER":
                            currentUser = arg;
                            authenticated = false;
                            out.println("331 Username OK, need password");
                            break;

                        case "PASS":
                            if (DEFAULT_USER.equals(currentUser) && DEFAULT_PASS.equals(arg)) {
                                authenticated = true;
                                out.println("230 Login successful");
                            } else {
                                out.println("530 Login incorrect");
                            }
                            break;

                        case "LIST":
                            if (!authenticated) {
                                out.println("530 Please login first");
                                break;
                            }
                            handleList(out);
                            break;

                        case "STOR":
                            if (!authenticated) {
                                out.println("530 Please login first");
                                break;
                            }
                            if (arg.isEmpty()) {
                                out.println("501 Missing filename");
                                break;
                            }
                            handleStor(out, new File(arg).getName());
                            break;

                        case "RETR":
                            if (!authenticated) {
                                out.println("530 Please login first");
                                break;
                            }
                            if (arg.isEmpty()) {
                                out.println("501 Missing filename");
                                break;
                            }
                            handleRetr(out, new File(arg).getName());
                            break;

                        case "QUIT":
                            out.println("221 Goodbye");
                            return;

                        default:
                            out.println("502 Command not implemented: " + cmd);
                            break;
                    }
                }
            } catch (IOException e) {
                System.out.println("[PI-Server] Dong ket noi client: " + e.getMessage());
            }
        }

        private void handleList(PrintWriter controlOut) throws IOException {
            try (ServerSocket dataServer = new ServerSocket(0)) {
                controlOut.println("150 DATA_PORT " + dataServer.getLocalPort());
                try (Socket dataSocket = dataServer.accept();
                     PrintWriter dataOut = new PrintWriter(
                             new OutputStreamWriter(dataSocket.getOutputStream(), StandardCharsets.UTF_8), true)) {
                    File[] files = rootDir.listFiles();
                    if (files != null && files.length > 0) {
                        for (File f : files) {
                            String type = f.isDirectory() ? "[DIR] " : "[FILE]";
                            dataOut.printf("%s %-30s %10d bytes%n", type, f.getName(), f.length());
                        }
                    } else {
                        dataOut.println("(Thu muc rong)");
                    }
                }
                controlOut.println("226 Directory send OK");
            }
        }

        private void handleStor(PrintWriter controlOut, String fileName) throws IOException {
            File target = new File(rootDir, fileName);
            try (ServerSocket dataServer = new ServerSocket(0)) {
                controlOut.println("150 DATA_PORT " + dataServer.getLocalPort());
                try (Socket dataSocket = dataServer.accept();
                     InputStream dataIn = dataSocket.getInputStream();
                     FileOutputStream fos = new FileOutputStream(target)) {
                    byte[] buffer = new byte[8192];
                    int read;
                    while ((read = dataIn.read(buffer)) != -1) {
                        fos.write(buffer, 0, read);
                    }
                }
                System.out.println("[DTP-Server] Da nhan file: " + target.getName() + " (" + target.length() + " bytes)");
                controlOut.println("226 Transfer complete (" + target.length() + " bytes)");
            }
        }

        private void handleRetr(PrintWriter controlOut, String fileName) throws IOException {
            File target = new File(rootDir, fileName);
            if (!target.exists() || !target.isFile()) {
                controlOut.println("550 File not found: " + fileName);
                return;
            }
            try (ServerSocket dataServer = new ServerSocket(0)) {
                controlOut.println("150 DATA_PORT " + dataServer.getLocalPort());
                try (Socket dataSocket = dataServer.accept();
                     FileInputStream fis = new FileInputStream(target);
                     OutputStream dataOut = dataSocket.getOutputStream()) {
                    byte[] buffer = new byte[8192];
                    int read;
                    while ((read = fis.read(buffer)) != -1) {
                        dataOut.write(buffer, 0, read);
                    }
                    dataOut.flush();
                }
                System.out.println("[DTP-Server] Da gui file: " + target.getName() + " (" + target.length() + " bytes)");
                controlOut.println("226 Transfer complete");
            }
        }
    }
}
