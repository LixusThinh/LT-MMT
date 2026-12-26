package bai09_udpmulticast;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.imageio.ImageIO;

/**
 * BAI09-BT04* (Slide 18): Server mo phong phat luong Streaming Video (MJPEG qua UDP Multicast).
 * Phat cac khung hinh JPEG lien tuc o 15 FPS toi nhom Multicast de nhieu Client cung xem.
 */
public class Bai09_BT04_StreamServer {

    public static final String MULTICAST_GROUP = "230.0.0.4";
    public static final int PORT = 4449;
    private static final int WIDTH = 480;
    private static final int HEIGHT = 270;
    private static final int FPS = 15;

    public static void main(String[] args) {
        System.out.println("Video StreamServer dang phat MJPEG toi nhom "
                + MULTICAST_GROUP + ":" + PORT + " (" + FPS + " FPS)...");
        System.out.println("Nhan Ctrl+C de dung phat.");

        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
        BufferedImage frame = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);

        try (MulticastSocket socket = new MulticastSocket()) {
            socket.setTimeToLive(1);
            InetAddress group = InetAddress.getByName(MULTICAST_GROUP);

            int ballX = 60, ballY = 60, dx = 7, dy = 5;
            long frameIndex = 0;

            while (true) {
                long t0 = System.currentTimeMillis();
                frameIndex++;

                // Cap nhat vi tri bong chuyen dong
                ballX += dx;
                ballY += dy;
                if (ballX <= 20 || ballX >= WIDTH - 60) {
                    dx = -dx;
                }
                if (ballY <= 50 || ballY >= HEIGHT - 60) {
                    dy = -dy;
                }

                // Ve khung hinh video mo phong
                Graphics2D g = frame.createGraphics();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(new Color(20, 26, 38));
                g.fillRect(0, 0, WIDTH, HEIGHT);

                g.setColor(new Color(45, 58, 82));
                for (int x = 0; x < WIDTH; x += 40) {
                    g.drawLine(x, 0, x, HEIGHT);
                }
                for (int y = 0; y < HEIGHT; y += 40) {
                    g.drawLine(0, y, WIDTH, y);
                }

                g.setColor(new Color(0, 200, 150));
                g.fillOval(ballX, ballY, 44, 44);

                g.setColor(Color.WHITE);
                g.setFont(new Font("SansSerif", Font.BOLD, 16));
                g.drawString("LIVE MULTICAST STREAM  |  Frame #" + frameIndex, 14, 26);

                g.setColor(new Color(255, 210, 80));
                g.setFont(new Font("Monospaced", Font.PLAIN, 14));
                g.drawString("Time: " + LocalTime.now().format(timeFmt) + "  |  " + FPS + " FPS", 14, HEIGHT - 14);
                g.dispose();

                // Nen khung hinh sang JPEG (< 65KB) va gui qua Multicast
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ImageIO.write(frame, "jpg", baos);
                byte[] jpegBytes = baos.toByteArray();

                if (jpegBytes.length <= 65000) {
                    DatagramPacket packet = new DatagramPacket(jpegBytes, jpegBytes.length, group, PORT);
                    socket.send(packet);
                }

                if (frameIndex % 30 == 0) {
                    System.out.println("[StreamServer] Da phat frame #" + frameIndex
                            + " (" + jpegBytes.length + " bytes)");
                }

                long sleepMs = (1000L / FPS) - (System.currentTimeMillis() - t0);
                if (sleepMs > 0) {
                    Thread.sleep(sleepMs);
                }
            }
        } catch (IOException | InterruptedException e) {
            System.out.println("StreamServer dung: " + e.getMessage());
        }
    }
}
