package bai06_tcpsocket;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * BAI06-BT02: TCP Server
 * Nhan hai so nguyen va phep toan (+, -, *, /) tu client theo dinh dang so1@pheptoan@so2,
 * thuc hien tinh toan va tra ket qua ve cho client.
 *
 * @author lixus
 */
public class BAI06_BT02_Server {

    public static final int PORT = 1234;

    public static void main(String[] args) {
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("Server dang lang nghe tai cong " + PORT + "...");
            while (true) {
                try (Socket socket = server.accept();
                     Scanner in = new Scanner(socket.getInputStream(), StandardCharsets.UTF_8);
                     PrintWriter out = new PrintWriter(
                             new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {

                    if (!in.hasNextLine()) {
                        continue;
                    }
                    String chuoi = in.nextLine().trim();
                    String[] parts = chuoi.split("@");
                    if (parts.length != 3) {
                        out.println("Loi: Du lieu khong dung dinh dang so1@pheptoan@so2");
                        continue;
                    }

                    int so1 = Integer.parseInt(parts[0].trim());
                    String pheptoan = parts[1].trim();
                    int so2 = Integer.parseInt(parts[2].trim());

                    switch (pheptoan) {
                        case "+":
                            out.println(so1 + so2);
                            break;
                        case "-":
                            out.println(so1 - so2);
                            break;
                        case "*":
                            out.println(so1 * so2);
                            break;
                        case "/":
                            if (so2 == 0) {
                                out.println("Loi: Khong the chia cho 0");
                            } else {
                                out.println((float) so1 / so2);
                            }
                            break;
                        default:
                            out.println("Loi: Phep toan khong hop le (" + pheptoan + ")");
                            break;
                    }
                } catch (NumberFormatException e) {
                    System.err.println("Du lieu so khong hop le: " + e.getMessage());
                } catch (IOException e) {
                    System.err.println("Loi ket noi voi client: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Khong the khoi dong server: " + e.getMessage());
        }
    }
}
