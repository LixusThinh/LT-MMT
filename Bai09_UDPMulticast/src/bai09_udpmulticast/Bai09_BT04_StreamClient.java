package bai09_udpmulticast;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * BAI09-BT04* (Slide 18): Client tham gia nhom Multicast, nhan luong JPEG video va hien thi len man hinh.
 */
public class Bai09_BT04_StreamClient extends JFrame {

    private final JLabel lblVideo = new JLabel("Dang cho luong video tu StreamServer...", SwingConstants.CENTER);
    private final JLabel lblStatus = new JLabel("Trang thai: Dang ket noi...", SwingConstants.LEFT);

    public Bai09_BT04_StreamClient() {
        setTitle("BAI09-BT04: Multicast Video Stream Client");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        lblVideo.setOpaque(true);
        lblVideo.setBackground(Color.BLACK);
        lblVideo.setForeground(Color.WHITE);

        add(lblVideo, BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);

        setSize(520, 340);
        setLocationRelativeTo(null);
    }

    public void startReceiving() {
        Thread receiver = new Thread(() -> {
            try {
                InetAddress group = InetAddress.getByName(Bai09_BT04_StreamServer.MULTICAST_GROUP);
                InetSocketAddress groupAddr = new InetSocketAddress(group, Bai09_BT04_StreamServer.PORT);

                try (MulticastSocket socket = new MulticastSocket(Bai09_BT04_StreamServer.PORT)) {
                    socket.joinGroup(groupAddr, null);
                    SwingUtilities.invokeLater(() -> lblStatus.setText("Da tham gia nhom "
                            + Bai09_BT04_StreamServer.MULTICAST_GROUP + ":" + Bai09_BT04_StreamServer.PORT));

                    byte[] buffer = new byte[65507];
                    long frameCount = 0;

                    while (true) {
                        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                        socket.receive(packet);
                        BufferedImage img = ImageIO.read(
                                new ByteArrayInputStream(packet.getData(), 0, packet.getLength()));
                        if (img != null) {
                            frameCount++;
                            long count = frameCount;
                            int size = packet.getLength();
                            SwingUtilities.invokeLater(() -> {
                                lblVideo.setText(null);
                                lblVideo.setIcon(new ImageIcon(img));
                                lblStatus.setText("Dang phat | Frame #" + count + " (" + size + " bytes)");
                            });
                        }
                    }
                }
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> lblStatus.setText("Loi nhan stream: " + e.getMessage()));
            }
        }, "StreamClientReceiver");
        receiver.setDaemon(true);
        receiver.start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Bai09_BT04_StreamClient client = new Bai09_BT04_StreamClient();
            client.setVisible(true);
            client.startReceiving();
        });
    }
}
