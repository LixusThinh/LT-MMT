package bai06_tcpsocket;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * BAI06-BT02: TCP Client
 * Nhap hai so nguyen va phep toan (+, -, *, /), gui len server va hien thi ket qua.
 *
 * @author lixus
 */
public class BAI06_BT02_Client {

    public static final int SERVER_PORT = 1234;

    public static void main(String[] args) {
        String host = (args.length > 0) ? args[0] : "127.0.0.1";

        Scanner userIn = new Scanner(System.in, StandardCharsets.UTF_8);
        System.out.print("Nhap so thu nhat: ");
        int so1 = userIn.nextInt();
        System.out.print("Nhap so thu hai: ");
        int so2 = userIn.nextInt();
        System.out.print("Nhap phep toan (+, -, *, /): ");
        String pheptoan = userIn.next();

        String chuoi = so1 + "@" + pheptoan + "@" + so2;

        try (Socket socket = new Socket(host, SERVER_PORT);
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             Scanner serverIn = new Scanner(socket.getInputStream(), StandardCharsets.UTF_8)) {

            out.println(chuoi);
            if (serverIn.hasNextLine()) {
                String ketqua = serverIn.nextLine().trim();
                System.out.println("Ket qua: " + ketqua);
            } else {
                System.out.println("Khong nhan duoc phan hoi tu server.");
            }
        } catch (IOException e) {
            System.err.println("Loi client: " + e.getMessage());
        }
    }
}
