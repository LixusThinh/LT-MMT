package bai06_tcpsocket.bt03;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

/**
 * BAI06-BT03: Client ket noi TCP Socket va gui 1 file len Server.
 */
public class FTPClientBT03 {

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            System.out.print("Nhap IP Server (mac dinh 127.0.0.1): ");
            String host = sc.nextLine().trim();
            if (host.isEmpty()) {
                host = "127.0.0.1";
            }

            System.out.print("Nhap duong dan file can gui: ");
            String filePath = sc.nextLine().trim();
            File file = new File(filePath);
            if (!file.exists() || !file.isFile()) {
                System.out.println("File khong ton tai: " + filePath);
                return;
            }

            try (Socket socket = new Socket(host, FTPServerBT03.PORT);
                 DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
                 DataInputStream dis = new DataInputStream(socket.getInputStream());
                 FileInputStream fis = new FileInputStream(file)) {

                dos.writeUTF(file.getName());
                dos.writeLong(file.length());

                byte[] buffer = new byte[8192];
                int read;
                while ((read = fis.read(buffer)) != -1) {
                    dos.write(buffer, 0, read);
                }
                dos.flush();

                String response = dis.readUTF();
                System.out.println("[Client] Phan hoi tu Server: " + response);
            }
        } catch (IOException e) {
            System.out.println("Loi gui file: " + e.getMessage());
        }
    }
}
