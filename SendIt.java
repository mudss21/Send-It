import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.net.Socket;

public class FileSenderGUI extends JFrame {

    private JTextField ipField, portField, fileField;
    private JLabel statusLabel;
    private JProgressBar progressBar;
    private File selectedFile;

    public FileSenderGUI() {
        setTitle("File Sender - Client");
        setSize(500, 200);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(5, 1, 10, 10));

        JPanel ipPortPanel = new JPanel(new GridLayout(1, 4, 5, 5));
        ipPortPanel.add(new JLabel("Server IP:"));
        ipField = new JTextField("192.168.1.100");
        ipPortPanel.add(ipField);
        ipPortPanel.add(new JLabel("Port:"));
        portField = new JTextField("5000");
        ipPortPanel.add(portField);
        add(ipPortPanel);

        JPanel filePanel = new JPanel(new BorderLayout(5, 5));
        fileField = new JTextField();
        fileField.setEditable(false);
        JButton browseButton = new JButton("Browse");
        filePanel.add(fileField, BorderLayout.CENTER);
        filePanel.add(browseButton, BorderLayout.EAST);
        add(filePanel);

        JButton sendButton = new JButton("Send File");
        add(sendButton);

        progressBar = new JProgressBar();
        progressBar.setStringPainted(true);
        add(progressBar);

        statusLabel = new JLabel("Select a file to send.", JLabel.CENTER);
        add(statusLabel);

        browseButton.addActionListener((ActionEvent e) -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                selectedFile = chooser.getSelectedFile();
                fileField.setText(selectedFile.getAbsolutePath());
                statusLabel.setText("Selected: " + selectedFile.getName());
            }
        });

        sendButton.addActionListener((ActionEvent e) -> {
            if (selectedFile == null || !selectedFile.exists()) {
                JOptionPane.showMessageDialog(this, "Please select a valid file.");
                return;
            }

            new Thread(this::sendFile).start();
        });

        setVisible(true);
    }

    private void sendFile() {
        try {
            String ip = ipField.getText().trim();
            int port = Integer.parseInt(portField.getText().trim());

            try (Socket socket = new Socket(ip, port);
                 FileInputStream fis = new FileInputStream(selectedFile);
                 DataOutputStream dos = new DataOutputStream(socket.getOutputStream())) {

                dos.writeUTF(selectedFile.getName());
                dos.writeLong(selectedFile.length());

                byte[] buffer = new byte[4096];
                long totalSent = 0;
                int bytesRead;

                long startTime = System.currentTimeMillis();

                progressBar.setValue(0);
                statusLabel.setText("Sending: " + selectedFile.getName());

                while ((bytesRead = fis.read(buffer)) != -1) {
                    dos.write(buffer, 0, bytesRead);
                    totalSent += bytesRead;

                    int progress = (int) ((totalSent * 100) / selectedFile.length());
                    progressBar.setValue(progress);

                    long elapsed = System.currentTimeMillis() - startTime;
                    double rate = elapsed > 0 ? (totalSent / 1024.0) / (elapsed / 1000.0) : 0;
                    progressBar.setString(String.format("Sent: %.2f%%, %.2f KB/s", (totalSent * 100.0 / selectedFile.length()), rate));
                }

                statusLabel.setText("File sent successfully.");
                progressBar.setString("Transfer complete!");

            }

        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Failed: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(FileSenderGUI::new);
    }
}
