import javax.swing.*;
import java.awt.*;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NetworkScannerGUI {

    static JTextArea output;
    static JProgressBar progressBar;
    static JLabel progressLabel;

    static int openCount = 0;
    static int totalScanned = 0;

    public static void main(String[] args) {

        JFrame frame = new JFrame("⚡ Advanced Network Scanner");
        frame.setSize(700, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(new Color(15, 15, 15));

        JPanel panel = new JPanel();
        panel.setBackground(new Color(30, 30, 30));
        panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JTextField ipField = new JTextField(12);
        JTextField startPort = new JTextField(5);
        JTextField endPort = new JTextField(5);

        JButton scanBtn = new JButton("Start Scan");
        JButton nmapBtn = new JButton("Nmap Scan");

        styleField(ipField);
        styleField(startPort);
        styleField(endPort);
        styleButton(scanBtn);
        styleButton(nmapBtn);

        JLabel ipLabel = new JLabel("IP:");
        JLabel fromLabel = new JLabel("From:");
        JLabel toLabel = new JLabel("To:");

        ipLabel.setForeground(Color.WHITE);
        fromLabel.setForeground(Color.WHITE);
        toLabel.setForeground(Color.WHITE);

        panel.add(ipLabel);
        panel.add(ipField);
        panel.add(fromLabel);
        panel.add(startPort);
        panel.add(toLabel);
        panel.add(endPort);
        panel.add(scanBtn);
        panel.add(nmapBtn);

        frame.add(panel, BorderLayout.NORTH);

        output = new JTextArea();
        output.setEditable(false);
        output.setBackground(new Color(10, 10, 10));
        output.setForeground(new Color(0, 255, 150));
        output.setFont(new Font("Consolas", Font.PLAIN, 13));

        frame.add(new JScrollPane(output), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(new Color(20, 20, 20));

        progressBar = new JProgressBar();
        progressLabel = new JLabel("Progress: 0%");
        progressLabel.setForeground(Color.WHITE);
        progressLabel.setHorizontalAlignment(SwingConstants.CENTER);

        bottom.add(progressBar, BorderLayout.CENTER);
        bottom.add(progressLabel, BorderLayout.SOUTH);

        frame.add(bottom, BorderLayout.SOUTH);

        // ===== CUSTOM SCAN =====
        scanBtn.addActionListener(e -> {
            try {
                String ip = ipField.getText().trim();
                int start = Integer.parseInt(startPort.getText().trim());
                int end = Integer.parseInt(endPort.getText().trim());

                if (ip.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Enter IP!");
                    return;
                }

                if (start > end) {
                    JOptionPane.showMessageDialog(frame, "Invalid range!");
                    return;
                }

                output.setText("⚡ Scanning started...\n\n");

                openCount = 0;
                totalScanned = 0;

                int total = end - start + 1;

                progressBar.setMaximum(total);
                progressBar.setValue(0);

                ExecutorService executor = Executors.newFixedThreadPool(50);

                for (int port = start; port <= end; port++) {
                    int currentPort = port;
                    executor.execute(() -> scanPort(ip, currentPort, total));
                }

                executor.shutdown();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Invalid input!");
            }
        });

        // ===== NMAP SCAN =====
        nmapBtn.addActionListener(e -> {

            String ip = ipField.getText().trim();

            if (ip.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Enter IP!");
                return;
            }

            output.setText("⚡ Running Nmap Scan...\n\n");

            new Thread(() -> runNmapScan(ip)).start();
        });

        frame.setVisible(true);
    }

    // ===== CUSTOM SCAN =====
    static void scanPort(String ip, int port, int total) {

        try {
            Socket socket = new Socket();
            socket.connect(new InetSocketAddress(ip, port), 200);
            socket.close();

            String service = detectService(port);

            SwingUtilities.invokeLater(() -> {
                output.append("✔ [OPEN] Port " + port + " (" + service + ")\n");
                openCount++;
                updateProgress(total);
            });

        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> {
                updateProgress(total);
            });
        }
    }

    // ===== PROGRESS =====
    static void updateProgress(int total) {

        totalScanned++;
        progressBar.setValue(totalScanned);

        int percent = (int)((totalScanned * 100.0) / total);
        progressLabel.setText("Progress: " + percent + "%");

        if (totalScanned == total) {
            output.append("\n==============================\n");
            output.append("✔ Scan Completed\n");
            output.append("🔓 Open Ports: " + openCount + "\n");
            output.append("🔒 Closed Ports: " + (total - openCount) + "\n");
            output.append("==============================\n");
        }
    }

    // ===== NMAP METHOD =====
    static void runNmapScan(String target) {
        try {

        	ProcessBuilder pb = new ProcessBuilder(
        		    "/opt/homebrew/bin/nmap",
        		    "-p", "1-1000", target
        		);
            pb.redirectErrorStream(true);

            Process process = pb.start();

            java.io.BufferedReader reader = new java.io.BufferedReader(
                    new java.io.InputStreamReader(process.getInputStream())
            );

            String line;

            while ((line = reader.readLine()) != null) {
                String finalLine = line;

                SwingUtilities.invokeLater(() -> {
                    output.append(finalLine + "\n");
                });
            }

            process.waitFor();

            SwingUtilities.invokeLater(() -> {
                output.append("\n✔ Nmap Scan Completed\n");
            });

        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> {
                output.append("❌ Nmap not installed or not found\n");
            });
        }
    }

    // ===== SERVICE DETECTION =====
    static String detectService(int port) {
        switch (port) {
            case 80: return "HTTP";
            case 443: return "HTTPS";
            case 22: return "SSH";
            case 21: return "FTP";
            case 3306: return "MySQL";
            case 5432: return "PostgreSQL";
            default: return "Unknown";
        }
    }

    // ===== UI =====
    static void styleField(JTextField field) {
        field.setBackground(new Color(40, 40, 40));
        field.setForeground(Color.WHITE);
        field.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
    }

    static void styleButton(JButton btn) {
        btn.setBackground(new Color(0, 255, 150));
        btn.setForeground(Color.BLACK);
    }
}