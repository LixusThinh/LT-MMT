package bai07_udpsocket;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.net.DatagramSocket;
import java.net.InetAddress;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * BAI07-BT02: Giao dien Swing cho phep nguoi dung chon file va gui len UDP Server (UDPFileServerBT01).
 */
public class UDPFileClientBT02 extends JFrame {

    private final JTextField txtHost = new JTextField("127.0.0.1", 12);
    private final JTextField txtPort = new JTextField(String.valueOf(UDPFileServerBT01.PORT), 6);
    private final JTextField txtFilePath = new JTextField(28);
    private final JProgressBar progressBar = new JProgressBar(0, 100);
    private final JTextArea txtLog = new JTextArea(10, 45);
    private final JButton btnBrowse = new JButton("Chon file...");
    private final JButton btnSend = new JButton("Gui file len Server");

    public UDPFileClientBT02() {
        setTitle("BAI07-BT02: UDP File Upload Client");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBorder(BorderFactory.createTitledBorder("Thong tin ket noi & File"));
        topPanel.add(new JLabel("Server IP:"));
        topPanel.add(txtHost);
        topPanel.add(new JLabel("Port:"));
        topPanel.add(txtPort);

        JPanel filePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtFilePath.setEditable(false);
        filePanel.add(new JLabel("File:"));
        filePanel.add(txtFilePath);
        filePanel.add(btnBrowse);
        filePanel.add(btnSend);

        JPanel northContainer = new JPanel(new BorderLayout());
        northContainer.add(topPanel, BorderLayout.NORTH);
        northContainer.add(filePanel, BorderLayout.SOUTH);

        progressBar.setStringPainted(true);
        txtLog.setEditable(false);

        add(northContainer, BorderLayout.NORTH);
        add(new JScrollPane(txtLog), BorderLayout.CENTER);
        add(progressBar, BorderLayout.SOUTH);

        btnBrowse.addActionListener(e -> chooseFile());
        btnSend.addActionListener(e -> sendSelectedFile());

        pack();
        setLocationRelativeTo(null);
    }

    private void chooseFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            txtFilePath.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void sendSelectedFile() {
        String path = txtFilePath.getText().trim();
        if (path.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui long chon file can gui!");
            return;
        }
        File file = new File(path);
        if (!file.exists() || !file.isFile()) {
            JOptionPane.showMessageDialog(this, "File khong ton tai!");
            return;
        }

        String host = txtHost.getText().trim();
        int port;
        try {
            port = Integer.parseInt(txtPort.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Port khong hop le!");
            return;
        }

        btnSend.setEnabled(false);
        progressBar.setValue(0);
        appendLog("Bat dau gui file: " + file.getName() + " (" + file.length() + " bytes)...");

        new Thread(() -> {
            try (DatagramSocket socket = new DatagramSocket()) {
                socket.setSoTimeout(10_000);
                InetAddress addr = InetAddress.getByName(host);
                UDPFileTransfer.sendFile(socket, addr, port, file, UDPFileServerBT01.SAVE_DIR,
                        percent -> SwingUtilities.invokeLater(() -> progressBar.setValue(percent)));
                appendLog("=> Gui file thanh cong!");
            } catch (Exception ex) {
                appendLog("=> Loi gui file: " + ex.getMessage());
            } finally {
                SwingUtilities.invokeLater(() -> btnSend.setEnabled(true));
            }
        }).start();
    }

    private void appendLog(String msg) {
        SwingUtilities.invokeLater(() -> txtLog.append(msg + "\n"));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new UDPFileClientBT02().setVisible(true));
    }
}
