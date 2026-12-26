package bai07_udpsocket;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * BAI07-BT03: Giao dien Swing cho phep gui file len Server va chon file tai ve tu Server qua UDP.
 */
public class UDPFileClientBT03 extends JFrame {

    private final JTextField txtHost = new JTextField("127.0.0.1", 12);
    private final JTextField txtPort = new JTextField(String.valueOf(UDPFileServerBT03.PORT), 6);
    private final DefaultListModel<String> serverFilesModel = new DefaultListModel<>();
    private final JList<String> lstServerFiles = new JList<>(serverFilesModel);
    private final JProgressBar progressBar = new JProgressBar(0, 100);
    private final JTextArea txtLog = new JTextArea(10, 40);

    private final JButton btnRefresh = new JButton("Lam moi DS Server");
    private final JButton btnUpload = new JButton("Chon file & Upload");
    private final JButton btnDownload = new JButton("Tai file da chon");

    public UDPFileClientBT03() {
        setTitle("BAI07-BT03: UDP File Upload & Download Client");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Server IP:"));
        topPanel.add(txtHost);
        topPanel.add(new JLabel("Port:"));
        topPanel.add(txtPort);
        topPanel.add(btnRefresh);
        topPanel.add(btnUpload);
        topPanel.add(btnDownload);

        JScrollPane listScroll = new JScrollPane(lstServerFiles);
        listScroll.setBorder(BorderFactory.createTitledBorder("Danh sach file tren Server"));

        txtLog.setEditable(false);
        JScrollPane logScroll = new JScrollPane(txtLog);
        logScroll.setBorder(BorderFactory.createTitledBorder("Nhat ky"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, listScroll, logScroll);
        splitPane.setDividerLocation(240);

        progressBar.setStringPainted(true);

        add(topPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
        add(progressBar, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> refreshServerList());
        btnUpload.addActionListener(e -> uploadFile());
        btnDownload.addActionListener(e -> downloadFile());

        setSize(760, 440);
        setLocationRelativeTo(null);
    }

    private void refreshServerList() {
        new Thread(() -> {
            try (DatagramSocket socket = new DatagramSocket()) {
                socket.setSoTimeout(8_000);
                InetAddress addr = InetAddress.getByName(txtHost.getText().trim());
                int port = Integer.parseInt(txtPort.getText().trim());

                byte[] cmd = "LIST".getBytes(StandardCharsets.UTF_8);
                socket.send(new DatagramPacket(cmd, cmd.length, addr, port));

                byte[] buf = new byte[64 * 1024];
                DatagramPacket resp = new DatagramPacket(buf, buf.length);
                socket.receive(resp);

                String body = new String(resp.getData(), 0, resp.getLength(), StandardCharsets.UTF_8).trim();
                SwingUtilities.invokeLater(() -> {
                    serverFilesModel.clear();
                    if (!body.isEmpty()) {
                        for (String name : body.split("\\r?\\n")) {
                            if (!name.trim().isEmpty()) {
                                serverFilesModel.addElement(name.trim());
                            }
                        }
                    }
                });
                appendLog("Da cap nhat danh sach file tu Server (" + serverFilesModel.size() + " file).");
            } catch (Exception ex) {
                appendLog("Loi lay danh sach file: " + ex.getMessage());
            }
        }).start();
    }

    private void uploadFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        progressBar.setValue(0);
        appendLog("Dang upload: " + file.getName() + " (" + file.length() + " bytes)...");

        new Thread(() -> {
            try (DatagramSocket socket = new DatagramSocket()) {
                socket.setSoTimeout(10_000);
                InetAddress addr = InetAddress.getByName(txtHost.getText().trim());
                int port = Integer.parseInt(txtPort.getText().trim());

                byte[] cmd = "UPLOAD".getBytes(StandardCharsets.UTF_8);
                socket.send(new DatagramPacket(cmd, cmd.length, addr, port));
                UDPFileTransfer.waitForAck(socket);

                UDPFileTransfer.sendFile(socket, addr, port, file, UDPFileServerBT03.ROOT_DIR,
                        p -> SwingUtilities.invokeLater(() -> progressBar.setValue(p)));
                appendLog("=> Upload thanh cong: " + file.getName());
                refreshServerList();
            } catch (Exception ex) {
                appendLog("=> Loi upload: " + ex.getMessage());
            }
        }).start();
    }

    private void downloadFile() {
        String selected = lstServerFiles.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Vui long chon 1 file trong danh sach Server!");
            return;
        }
        JFileChooser dirChooser = new JFileChooser();
        dirChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        dirChooser.setDialogTitle("Chon thu muc luu file tai ve");
        if (dirChooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File saveDir = dirChooser.getSelectedFile();
        progressBar.setValue(0);
        appendLog("Dang tai ve: " + selected + "...");

        new Thread(() -> {
            try (DatagramSocket socket = new DatagramSocket()) {
                socket.setSoTimeout(10_000);
                InetAddress addr = InetAddress.getByName(txtHost.getText().trim());
                int port = Integer.parseInt(txtPort.getText().trim());

                byte[] cmd = ("DOWNLOAD " + selected).getBytes(StandardCharsets.UTF_8);
                socket.send(new DatagramPacket(cmd, cmd.length, addr, port));

                File saved = UDPFileTransfer.receiveFile(socket, saveDir,
                        p -> SwingUtilities.invokeLater(() -> progressBar.setValue(p)));
                appendLog("=> Tai ve thanh cong tai: " + saved.getAbsolutePath());
            } catch (Exception ex) {
                appendLog("=> Loi download: " + ex.getMessage());
            }
        }).start();
    }

    private void appendLog(String msg) {
        SwingUtilities.invokeLater(() -> txtLog.append(msg + "\n"));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new UDPFileClientBT03().setVisible(true));
    }
}
