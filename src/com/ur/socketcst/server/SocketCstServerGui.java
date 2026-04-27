package com.ur.socketcst.server;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class SocketCstServerGui extends JFrame {
    private static final Color FRAME_BACKGROUND = new Color(240, 244, 248);
    private static final Color CARD_BACKGROUND = Color.WHITE;
    private static final Color ACCENT = new Color(15, 118, 110);
    private static final Color SUCCESS = new Color(22, 163, 74);
    private static final Color DANGER = new Color(220, 38, 38);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final JTextField portField = new JTextField("5050", 8);
    private final JButton startButton = new JButton("Start Server");
    private final JButton stopButton = new JButton("Stop Server");
    private final JLabel statusValue = new JLabel("Offline");
    private final JLabel clientCountValue = new JLabel("0 active clients");
    private final JLabel portValue = new JLabel("Port: -");
    private final JTextArea logArea = new JTextArea();
    private final SocketCstServerService serverService;

    public SocketCstServerGui() {
        super("Socket_CST Server Dashboard");
        this.serverService = new SocketCstServerService(new CentralDirectory(), new GuiServerEventListener());

        installFrame();
        setContentPane(buildContent());
        updateServerControls(false);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                serverService.stop();
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            installLookAndFeel();
            SocketCstServerGui frame = new SocketCstServerGui();
            frame.setVisible(true);
        });
    }

    private static void installLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to the default look and feel if the system one is unavailable.
        }
    }

    private void installFrame() {
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(760, 560));
        setSize(860, 620);
        setLocationRelativeTo(null);
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setBackground(FRAME_BACKGROUND);
        root.setBorder(new EmptyBorder(18, 18, 18, 18));

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildCenterContent(), BorderLayout.CENTER);
        return root;
    }

    private JComponent buildHeader() {
        JPanel header = createCard(new BorderLayout(10, 10));
        header.add(createHeading("Server Dashboard", "Start the central TCP server and monitor client activity."), BorderLayout.WEST);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controls.setOpaque(false);
        controls.add(new JLabel("Port"));
        portField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        controls.add(portField);

        stylePrimaryButton(startButton);
        startButton.addActionListener(event -> startServer());
        controls.add(startButton);

        styleSecondaryButton(stopButton);
        stopButton.addActionListener(event -> serverService.stop());
        controls.add(stopButton);
        header.add(controls, BorderLayout.EAST);
        return header;
    }

    private JComponent buildCenterContent() {
        JPanel center = new JPanel(new BorderLayout(16, 16));
        center.setOpaque(false);
        center.add(buildMetrics(), BorderLayout.NORTH);
        center.add(buildLogPanel(), BorderLayout.CENTER);
        return center;
    }

    private JComponent buildMetrics() {
        JPanel metrics = new JPanel(new GridLayout(1, 3, 12, 12));
        metrics.setOpaque(false);
        metrics.add(createMetricCard("Status", statusValue));
        metrics.add(createMetricCard("Connections", clientCountValue));
        metrics.add(createMetricCard("Listening Port", portValue));
        return metrics;
    }

    private JComponent buildLogPanel() {
        JPanel card = createCard(new BorderLayout(10, 10));
        card.add(createSectionTitle("Activity Log"), BorderLayout.NORTH);

        logArea.setEditable(false);
        logArea.setBackground(new Color(248, 250, 252));
        logArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        card.add(new JScrollPane(logArea), BorderLayout.CENTER);
        return card;
    }

    private void startServer() {
        int port;
        try {
            port = parsePort();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Port", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            serverService.start(port);
        } catch (IOException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Unable to Start Server", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int parsePort() {
        try {
            int port = Integer.parseInt(portField.getText().trim());
            if (port < 1 || port > 65535) {
                throw new IllegalArgumentException("Port must be between 1 and 65535.");
            }
            return port;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Port must be a valid number.");
        }
    }

    private void updateServerControls(boolean running) {
        startButton.setEnabled(!running);
        stopButton.setEnabled(running);
        portField.setEnabled(!running);
        statusValue.setText(running ? "Online" : "Offline");
        statusValue.setForeground(running ? SUCCESS : DANGER);
        portValue.setText(running ? "Port: " + serverService.getPort() : "Port: -");
    }

    private void appendLog(String message) {
        String timestamp = LocalTime.now().format(TIME_FORMATTER);
        logArea.append("[" + timestamp + "] " + message + System.lineSeparator());
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private JPanel createMetricCard(String title, JLabel valueLabel) {
        JPanel card = createCard(new BorderLayout(6, 6));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI Semibold", Font.BOLD, 13));
        titleLabel.setForeground(new Color(71, 85, 105));
        valueLabel.setFont(new Font("Segoe UI Semibold", Font.BOLD, 18));
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createHeading(String title, String subtitle) {
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI Semibold", Font.BOLD, 23));
        titleLabel.setForeground(new Color(15, 23, 42));

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(71, 85, 105));

        heading.add(titleLabel);
        heading.add(Box.createVerticalStrut(4));
        heading.add(subtitleLabel);
        return heading;
    }

    private JLabel createSectionTitle(String title) {
        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI Semibold", Font.BOLD, 16));
        label.setForeground(new Color(15, 23, 42));
        return label;
    }

    private JPanel createCard(BorderLayout layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(CARD_BACKGROUND);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(218, 226, 237)),
                new EmptyBorder(16, 16, 16, 16)
        ));
        return panel;
    }

    private void stylePrimaryButton(JButton button) {
        button.setBackground(ACCENT);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(8, 16, 8, 16));
    }

    private void styleSecondaryButton(JButton button) {
        button.setBackground(new Color(226, 232, 240));
        button.setForeground(new Color(15, 23, 42));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(8, 16, 8, 16));
    }

    private final class GuiServerEventListener implements ServerEventListener {
        @Override
        public void onLogMessage(String message) {
            SwingUtilities.invokeLater(() -> appendLog(message));
        }

        @Override
        public void onStatusChanged(boolean running, int port) {
            SwingUtilities.invokeLater(() -> updateServerControls(running));
        }

        @Override
        public void onClientCountChanged(int clientCount) {
            SwingUtilities.invokeLater(() -> clientCountValue.setText(clientCount + " active clients"));
        }
    }
}
