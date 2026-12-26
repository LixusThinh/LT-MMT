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
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * BAI06-BT04 (Nang cao - Slide 34): FTP Client (PI User + DTP User) giao tiep qua Control & Data Connection.
 */
public class MiniFTPClient {

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            System.out.print("Nhap IP FTP Server (mac dinh 127.0.0.1): ");
            String host = sc.nextLine().trim();
            if (host.isEmpty()) {
                host = "127.0.0.1";
            }

            try (Socket controlSocket = new Socket(host, MiniFTPServer.CONTROL_PORT);
                 BufferedReader ctrlIn = new BufferedReader(
                         new InputStreamReader(controlSocket.getInputStream(), StandardCharsets.UTF_8));
                 PrintWriter ctrlOut = new PrintWriter(
                         new OutputStreamWriter(controlSocket.getOutputStream(), StandardCharsets.UTF_8), true)) {

                System.out.println("[Server] " + ctrlIn.readLine());
                System.out.println("Cac lenh ho tro: USER <ten>, PASS <mk>, LIST, STOR <duong_dan_file>, RETR <ten_file> [file_luu], QUIT");

                while (true) {
                    System.out.print("ftp> ");
                    if (!sc.hasNextLine()) {
                        break;
                    }
                    String input = sc.nextLine().trim();
                    if (input.isEmpty()) {
                        continue;
                    }

                    String[] parts = input.split("\\s+");
                    String cmd = parts[0].toUpperCase();

                    if ("LIST".equals(cmd)) {
                        ctrlOut.println("LIST");
                        String resp = ctrlIn.readLine();
                        System.out.println("[Server] " + resp);
                        if (resp != null && resp.startsWith("150 DATA_PORT ")) {
                            int dataPort = Integer.parseInt(resp.substring("150 DATA_PORT ".length()).trim());
                            try (Socket dataSocket = new Socket(host, dataPort);
                                 BufferedReader dataIn = new BufferedReader(
                                         new InputStreamReader(dataSocket.getInputStream(), StandardCharsets.UTF_8))) {
                                String line;
                                while ((line = dataIn.readLine()) != null) {
                                    System.out.println("  " + line);
                                }
                            }
                            System.out.println("[Server] " + ctrlIn.readLine());
                        }
                    } else if ("STOR".equals(cmd) && parts.length >= 2) {
                        File localFile = new File(parts[1]);
                        if (!localFile.exists() || !localFile.isFile()) {
                            System.out.println("File cuc bo khong ton tai: " + parts[1]);
                            continue;
                        }
                        ctrlOut.println("STOR " + localFile.getName());
                        String resp = ctrlIn.readLine();
                        System.out.println("[Server] " + resp);
                        if (resp != null && resp.startsWith("150 DATA_PORT ")) {
                            int dataPort = Integer.parseInt(resp.substring("150 DATA_PORT ".length()).trim());
                            try (Socket dataSocket = new Socket(host, dataPort);
                                 FileInputStream fis = new FileInputStream(localFile);
                                 OutputStream dataOut = dataSocket.getOutputStream()) {
                                byte[] buf = new byte[8192];
                                int read;
                                while ((read = fis.read(buf)) != -1) {
                                    dataOut.write(buf, 0, read);
                                }
                                dataOut.flush();
                            }
                            System.out.println("[Server] " + ctrlIn.readLine());
                        }
                    } else if ("RETR".equals(cmd) && parts.length >= 2) {
                        String remoteName = parts[1];
                        String localSavePath = parts.length >= 3 ? parts[2] : ("downloaded_" + remoteName);
                        ctrlOut.println("RETR " + remoteName);
                        String resp = ctrlIn.readLine();
                        System.out.println("[Server] " + resp);
                        if (resp != null && resp.startsWith("150 DATA_PORT ")) {
                            int dataPort = Integer.parseInt(resp.substring("150 DATA_PORT ".length()).trim());
                            try (Socket dataSocket = new Socket(host, dataPort);
                                 InputStream dataIn = dataSocket.getInputStream();
                                 FileOutputStream fos = new FileOutputStream(localSavePath)) {
                                byte[] buf = new byte[8192];
                                int read;
                                while ((read = dataIn.read(buf)) != -1) {
                                    fos.write(buf, 0, read);
                                }
                            }
                            System.out.println("Da tai ve thanh cong tai: " + localSavePath);
                            System.out.println("[Server] " + ctrlIn.readLine());
                        }
                    } else {
                        ctrlOut.println(input);
                        String resp = ctrlIn.readLine();
                        System.out.println("[Server] " + resp);
                        if ("QUIT".equals(cmd)) {
                            break;
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Loi MiniFTPClient: " + e.getMessage());
        }
    }
}
