package bai07_udpsocket;

import java.io.File;
import java.io.IOException;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Scanner;

/**
 * BAI07-BT01: UDP Client (Console) gui file chia nho 32KB + FileInfo len Server.
 */
public class UDPFileClientBT01 {

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in);
             DatagramSocket clientSocket = new DatagramSocket()) {

            clientSocket.setSoTimeout(10_000);

            System.out.print("Nhap IP Server (mac dinh 127.0.0.1): ");
            String host = sc.nextLine().trim();
            if (host.isEmpty()) {
                host = "127.0.0.1";
            }

            System.out.print("Nhap duong dan file can gui: ");
            String path = sc.nextLine().trim();
            File file = new File(path);
            if (!file.exists() || !file.isFile()) {
                System.out.println("File khong ton tai: " + path);
                return;
            }

            InetAddress serverAddr = InetAddress.getByName(host);
            System.out.println("Dang gui file '" + file.getName() + "' (" + file.length() + " bytes)...");

            UDPFileTransfer.sendFile(clientSocket, serverAddr, UDPFileServerBT01.PORT, file,
                    UDPFileServerBT01.SAVE_DIR,
                    percent -> System.out.print("\rTien trinh: " + percent + "%"));

            System.out.println("\nGui file qua UDP thanh cong!");
        } catch (IOException e) {
            System.out.println("Loi gui file UDP: " + e.getMessage());
        }
    }
}
