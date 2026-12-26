package bai06_tcpsocket;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * BAI06-BT01: TCP Client
 * Nhap chuoi ky tu tu ban phim, gui len server va hien thi chuoi chu hoa nhan duoc.
 *
 * @author lixus
 */
public class BAI06_BT01_Client {

    public static final int SERVER_PORT = 2007;

    public static void main(String[] args) {
        String hostname = (args.length > 0) ? args[0] : "localhost";

        try (Socket s = new Socket(hostname, SERVER_PORT);
             BufferedReader br = new BufferedReader(
                     new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter pw = new PrintWriter(
                     new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true);
             BufferedReader user = new BufferedReader(
                     new InputStreamReader(System.in, StandardCharsets.UTF_8))) {

            System.out.println("Da ket noi duoc voi server (" + hostname + ":" + SERVER_PORT + ")...");
            while (true) {
                System.out.print("Nhap chuoi (nhap 'exit' de thoat): ");
                String st = user.readLine();
                if (st == null || st.equalsIgnoreCase("exit")) {
                    pw.println("exit");
                    break;
                }
                pw.println(st);
                String response = br.readLine();
                if (response == null) {
                    System.out.println("Server da dong ket noi.");
                    break;
                }
                System.out.println("Ket qua tu server: " + response);
            }
        } catch (IOException e) {
            System.err.println("Loi client: " + e.getMessage());
        }
    }
}
