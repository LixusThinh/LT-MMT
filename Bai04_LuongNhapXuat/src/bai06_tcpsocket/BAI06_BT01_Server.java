package bai06_tcpsocket;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * BAI06-BT01: TCP Server
 * Nhan chuoi ky tu tu client, chuyen thanh chu hoa va gui tra lai client.
 *
 * @author lixus
 */
public class BAI06_BT01_Server {

    public static final int DEFAULT_PORT = 2007;

    public static void main(String[] args) {
        try (ServerSocket ss = new ServerSocket(DEFAULT_PORT)) {
            System.out.println("Server dang lang nghe tai cong " + DEFAULT_PORT + "...");
            while (true) {
                try (Socket s = ss.accept();
                     BufferedReader br = new BufferedReader(
                             new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
                     PrintWriter pw = new PrintWriter(
                             new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true)) {

                    System.out.println("Client da ket noi: " + s.getRemoteSocketAddress());
                    String line;
                    while ((line = br.readLine()) != null) {
                        if (line.equalsIgnoreCase("exit")) {
                            System.out.println("Client yeu cau ngat ket noi.");
                            break;
                        }
                        String upper = line.toUpperCase();
                        pw.println(upper);
                    }
                } catch (IOException e) {
                    System.err.println("Loi giao tiep voi client: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Khong the khoi dong server: " + e.getMessage());
        }
    }
}
