package com.ur.socketcst.client;

import com.ur.socketcst.common.DepartmentCatalog;
import com.ur.socketcst.common.PersonRecord;
import com.ur.socketcst.common.Response;
import com.ur.socketcst.common.ResponseType;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JList;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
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
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public final class SocketCstClientGui extends JFrame {
    private static final Color FRAME_BACKGROUND = new Color(240, 244, 248);
    private static final Color CARD_BACKGROUND = Color.WHITE;
    private static final Color ACCENT = new Color(14, 116, 144);
    private static final Color ACCENT_SOFT = new Color(224, 242, 254);
    private static final Color SUCCESS = new Color(22, 163, 74);
    private static final Color DANGER = new Color(220, 38, 38);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final JTextField hostField = new JTextField("127.0.0.1", 12);
    private final JTextField portField = new JTextField("5050", 6);
    private final JButton connectButton = new JButton("Connect");
    private final JButton disconnectButton = new JButton("Disconnect");
    private final JButton refreshButton = new JButton("Refresh Directory");

    private final JLabel statusValue = new JLabel("Disconnected");
    private final JLabel countValue = new JLabel("0 records");

    private final DirectoryTableModel allRecordsModel = new DirectoryTableModel();
    private final DirectoryTableModel departmentRecordsModel = new DirectoryTableModel();
    private final JTable allRecordsTable = createTable(allRecordsModel);
    private final JTable departmentTable = createTable(departmentRecordsModel);

    private final JTextField fullNameFirstField = new JTextField(12);
    private final JTextField fullNameLastField = new JTextField(12);
    private final JTextField lastNameDeptField = new JTextField(12);
    private final JComboBox<Integer> lookupDepartmentCombo = createDepartmentComboBox();
    private final JComboBox<Integer> departmentFilterCombo = createDepartmentComboBox();

    private final JButton emailFullNameButton = new JButton("Find Email");
    private final JButton phoneFullNameButton = new JButton("Find Phone");
    private final JButton emailDeptButton = new JButton("Find Email");
    private final JButton phoneDeptButton = new JButton("Find Phone");
    private final JButton loadDepartmentButton = new JButton("Load Department");

    private final JLabel resultStateLabel = new JLabel("Waiting for request");
    private final JTextArea resultArea = new JTextArea();
    private final JTextArea activityArea = new JTextArea();

    private DirectoryClientConnection connection;

    public SocketCstClientGui() {
        super("Socket_CST Client Workspace");
        installFrame();
        setContentPane(createWindowScrollPane(buildContent()));
        wireActions();
        updateConnectionState(false);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                disconnectFromServer(true);
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            installLookAndFeel();
            SocketCstClientGui frame = new SocketCstClientGui();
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
        setMinimumSize(new Dimension(920, 620));
        setSize(1240, 820);
        setLocationRelativeTo(null);
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setBackground(FRAME_BACKGROUND);
        root.setBorder(new EmptyBorder(18, 18, 18, 18));
        root.setPreferredSize(new Dimension(1180, 760));

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildWorkspace(), BorderLayout.CENTER);
        return root;
    }

    private JComponent buildHeader() {
        JPanel header = createCard(new BorderLayout(12, 12));
        header.add(createHeading("Client Workspace", "Connect to the central CST server, browse records, and run quick lookups."), BorderLayout.WEST);
        header.add(buildConnectionStrip(), BorderLayout.EAST);
        return header;
    }

    private JComponent buildConnectionStrip() {
        JPanel strip = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        strip.setOpaque(false);

        strip.add(new JLabel("Host"));
        hostField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        strip.add(hostField);

        strip.add(new JLabel("Port"));
        portField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        strip.add(portField);

        stylePrimaryButton(connectButton);
        strip.add(connectButton);

        styleSecondaryButton(disconnectButton);
        strip.add(disconnectButton);

        styleSoftButton(refreshButton);
        strip.add(refreshButton);
        return strip;
    }

    private JComponent buildWorkspace() {
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildDirectoryPanel(), buildActionPanel());
        splitPane.setResizeWeight(0.58);
        splitPane.setDividerSize(8);
        splitPane.setBorder(null);
        splitPane.setOpaque(false);
        splitPane.setPreferredSize(new Dimension(1120, 640));
        return splitPane;
    }

    private JComponent buildDirectoryPanel() {
        JPanel container = new JPanel(new BorderLayout(16, 16));
        container.setOpaque(false);
        container.add(buildOverviewCards(), BorderLayout.NORTH);

        JPanel card = createCard(new BorderLayout(12, 12));
        card.add(createSectionHeader("Central Directory", "Full list of available employees and students. Click a row to reuse that person in the lookup tools."), BorderLayout.NORTH);
        card.add(createContentScrollPane(allRecordsTable), BorderLayout.CENTER);
        container.add(card, BorderLayout.CENTER);
        return container;
    }

    private JComponent buildOverviewCards() {
        JPanel cards = new JPanel(new GridLayout(1, 2, 12, 12));
        cards.setOpaque(false);
        cards.add(createMetricCard("Connection Status", statusValue));
        cards.add(createMetricCard("Directory Size", countValue));
        return cards;
    }

    private JComponent buildActionPanel() {
        JPanel rightSide = new JPanel(new BorderLayout(16, 16));
        rightSide.setOpaque(false);
        rightSide.add(buildTabs(), BorderLayout.CENTER);
        rightSide.add(buildActivityPanel(), BorderLayout.SOUTH);
        return rightSide;
    }

    private JComponent buildTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI Semibold", Font.BOLD, 13));
        tabs.addTab("Lookup", createWorkspaceSectionScrollPane(buildLookupTab()));
        tabs.addTab("Department", createWorkspaceSectionScrollPane(buildDepartmentTab()));
        return tabs;
    }

    private JComponent buildLookupTab() {
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JPanel forms = new JPanel(new GridLayout(2, 1, 12, 12));
        forms.setOpaque(false);
        forms.add(buildFullNameLookupCard());
        forms.add(buildLastNameDepartmentLookupCard());
        forms.setAlignmentX(LEFT_ALIGNMENT);

        JComponent resultPanel = buildResultPanel();
        resultPanel.setAlignmentX(LEFT_ALIGNMENT);

        content.add(forms);
        content.add(Box.createVerticalStrut(12));
        content.add(resultPanel);
        content.setPreferredSize(new Dimension(460, 700));
        return content;
    }

    private JComponent buildDepartmentTab() {
        JPanel card = createCard(new BorderLayout(12, 12));
        card.add(createSectionHeader("Department Browser", "Filter the directory by department and inspect everyone assigned to it."), BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        controls.setOpaque(false);
        controls.add(new JLabel("Department"));
        controls.add(departmentFilterCombo);
        stylePrimaryButton(loadDepartmentButton);
        controls.add(loadDepartmentButton);

        JPanel body = new JPanel(new BorderLayout(12, 12));
        body.setOpaque(false);
        body.add(controls, BorderLayout.NORTH);
        body.add(createContentScrollPane(departmentTable), BorderLayout.CENTER);
        card.add(body, BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(460, 620));
        return card;
    }

    private JComponent buildActivityPanel() {
        JPanel card = createCard(new BorderLayout(10, 10));
        card.setPreferredSize(new Dimension(420, 180));
        card.add(createSectionTitle("Activity Feed"), BorderLayout.NORTH);

        activityArea.setEditable(false);
        activityArea.setBackground(new Color(248, 250, 252));
        activityArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        activityArea.setLineWrap(true);
        activityArea.setWrapStyleWord(true);
        card.add(createContentScrollPane(activityArea), BorderLayout.CENTER);
        return card;
    }

    private JComponent buildResultPanel() {
        JPanel card = createCard(new BorderLayout(10, 10));
        card.add(createSectionHeader("Request Result", "Lookup answers and validation messages appear here."), BorderLayout.NORTH);

        JPanel resultBox = new JPanel(new BorderLayout(8, 8));
        resultBox.setOpaque(true);
        resultBox.setBackground(new Color(248, 250, 252));
        resultBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                new EmptyBorder(12, 12, 12, 12)
        ));

        resultStateLabel.setFont(new Font("Segoe UI Semibold", Font.BOLD, 13));
        resultStateLabel.setForeground(new Color(51, 65, 85));
        resultBox.add(resultStateLabel, BorderLayout.NORTH);

        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setBackground(new Color(248, 250, 252));
        resultArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        resultArea.setText("Connect to the server to begin.");
        resultArea.setBorder(new EmptyBorder(4, 2, 4, 2));

        JScrollPane resultScrollPane = createContentScrollPane(resultArea);
        resultScrollPane.setPreferredSize(new Dimension(320, 180));
        resultBox.add(resultScrollPane, BorderLayout.CENTER);

        card.add(resultBox, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildFullNameLookupCard() {
        JPanel card = createCard(new BorderLayout(10, 10));
        card.add(createSectionHeader("Lookup by Full Name", "Use first name and last name to request an email address or phone number."), BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(2, 2, 10, 10));
        fields.setOpaque(false);
        fields.add(createLabeledField("First Name", fullNameFirstField));
        fields.add(createLabeledField("Last Name", fullNameLastField));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);
        stylePrimaryButton(emailFullNameButton);
        styleSoftButton(phoneFullNameButton);
        buttons.add(emailFullNameButton);
        buttons.add(phoneFullNameButton);

        JPanel body = new JPanel(new BorderLayout(10, 10));
        body.setOpaque(false);
        body.add(fields, BorderLayout.CENTER);
        body.add(buttons, BorderLayout.SOUTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildLastNameDepartmentLookupCard() {
        JPanel card = createCard(new BorderLayout(10, 10));
        card.add(createSectionHeader("Lookup by Last Name and Department", "Use the last name together with the department number when the first name is not available."), BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(2, 2, 10, 10));
        fields.setOpaque(false);
        fields.add(createLabeledField("Last Name", lastNameDeptField));
        fields.add(createLabeledField("Department", lookupDepartmentCombo));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);
        stylePrimaryButton(emailDeptButton);
        styleSoftButton(phoneDeptButton);
        buttons.add(emailDeptButton);
        buttons.add(phoneDeptButton);

        JPanel body = new JPanel(new BorderLayout(10, 10));
        body.setOpaque(false);
        body.add(fields, BorderLayout.CENTER);
        body.add(buttons, BorderLayout.SOUTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private void wireActions() {
        connectButton.addActionListener(event -> connectToServer());
        disconnectButton.addActionListener(event -> disconnectFromServer(false));
        refreshButton.addActionListener(event -> loadAllRecords());
        loadDepartmentButton.addActionListener(event -> loadDepartmentRecords());

        emailFullNameButton.addActionListener(event -> lookupByFullName(true));
        phoneFullNameButton.addActionListener(event -> lookupByFullName(false));
        emailDeptButton.addActionListener(event -> lookupByLastNameAndDepartment(true));
        phoneDeptButton.addActionListener(event -> lookupByLastNameAndDepartment(false));

        allRecordsTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                populateFieldsFromSelection();
            }
        });
    }

    private void connectToServer() {
        String host = hostField.getText().trim();
        if (host.isBlank()) {
            JOptionPane.showMessageDialog(this, "Host is required.", "Missing Host", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int port;
        try {
            port = parsePort();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Port", JOptionPane.ERROR_MESSAGE);
            return;
        }

        setBusy(true);
        appendActivity("Connecting to " + host + ":" + port + "...");

        new SwingWorker<Response, Void>() {
            private DirectoryClientConnection pendingConnection;

            @Override
            protected Response doInBackground() throws Exception {
                pendingConnection = new DirectoryClientConnection(host, port);
                pendingConnection.connect();
                return pendingConnection.requestAll();
            }

            @Override
            protected void done() {
                try {
                    Response response = get();
                    connection = pendingConnection;
                    updateConnectionState(true);
                    applyDirectoryResponse(response);
                    showResult("Connected to the central server and loaded the directory.", false);
                    appendActivity("Connection established.");
                } catch (Exception ex) {
                    if (pendingConnection != null) {
                        pendingConnection.close();
                    }
                    handleAsyncFailure("Connection failed", ex);
                } finally {
                    setBusy(false);
                }
            }
        }.execute();
    }

    private void disconnectFromServer(boolean silent) {
        if (connection != null) {
            connection.disconnect();
            connection = null;
        }

        updateConnectionState(false);
        departmentRecordsModel.setRecords(List.of());

        if (!silent) {
            showResult("Disconnected from the server.", false);
            appendActivity("Disconnected from the server.");
        }
    }

    private void loadAllRecords() {
        executeConnectedRequest("Refreshing directory", () -> connection.requestAll(), this::applyDirectoryResponse);
    }

    private void loadDepartmentRecords() {
        Integer departmentNumber = (Integer) departmentFilterCombo.getSelectedItem();
        if (departmentNumber == null) {
            showResult("Choose a department first.", true);
            return;
        }

        executeConnectedRequest(
                "Loading " + DepartmentCatalog.departmentLabel(departmentNumber),
                () -> connection.requestDepartment(departmentNumber),
                response -> {
                    if (response.getType() == ResponseType.LIST) {
                        departmentRecordsModel.setRecords(response.getRecords());
                        showResult("Loaded " + response.getRecords().size() + " record(s) for "
                                + DepartmentCatalog.departmentLabel(departmentNumber) + ".", false);
                    } else {
                        departmentRecordsModel.setRecords(List.of());
                        showResponseMessage(response);
                    }
                }
        );
    }

    private void lookupByFullName(boolean emailLookup) {
        String firstName = fullNameFirstField.getText().trim();
        String lastName = fullNameLastField.getText().trim();

        if (firstName.isBlank() || lastName.isBlank()) {
            showResult("Enter both first name and last name.", true);
            return;
        }

        String action = emailLookup ? "Requesting email by full name" : "Requesting phone by full name";
        executeConnectedRequest(
                action,
                () -> emailLookup
                        ? connection.requestEmailByFullName(firstName, lastName)
                        : connection.requestPhoneByFullName(firstName, lastName),
                this::showResponseMessage
        );
    }

    private void lookupByLastNameAndDepartment(boolean emailLookup) {
        String lastName = lastNameDeptField.getText().trim();
        Integer departmentNumber = (Integer) lookupDepartmentCombo.getSelectedItem();

        if (lastName.isBlank()) {
            showResult("Enter the last name before running that request.", true);
            return;
        }
        if (departmentNumber == null) {
            showResult("Choose a department first.", true);
            return;
        }

        String action = emailLookup ? "Requesting email by last name and department"
                : "Requesting phone by last name and department";
        executeConnectedRequest(
                action,
                () -> emailLookup
                        ? connection.requestEmailByLastNameAndDepartment(lastName, departmentNumber)
                        : connection.requestPhoneByLastNameAndDepartment(lastName, departmentNumber),
                this::showResponseMessage
        );
    }

    private void executeConnectedRequest(String activityLabel, Callable<Response> request, Consumer<Response> onSuccess) {
        if (connection == null || !connection.isConnected()) {
            showResult("Connect to the server first.", true);
            return;
        }

        setBusy(true);
        appendActivity(activityLabel + "...");

        new SwingWorker<Response, Void>() {
            @Override
            protected Response doInBackground() throws Exception {
                return request.call();
            }

            @Override
            protected void done() {
                try {
                    Response response = get();
                    onSuccess.accept(response);
                    appendActivity(activityLabel + " completed.");
                } catch (Exception ex) {
                    handleAsyncFailure(activityLabel + " failed", ex);
                } finally {
                    setBusy(false);
                }
            }
        }.execute();
    }

    private void applyDirectoryResponse(Response response) {
        if (response.getType() == ResponseType.LIST) {
            allRecordsModel.setRecords(response.getRecords());
            countValue.setText(response.getRecords().size() + " records");
            return;
        }
        showResponseMessage(response);
    }

    private void showResponseMessage(Response response) {
        boolean error = response.getType() == ResponseType.ERROR;
        if (response.getType() == ResponseType.LIST) {
            showResult("Received " + response.getRecords().size() + " record(s).", false);
            return;
        }

        showResult(response.getPayload(), error);
    }

    private void showResult(String message, boolean error) {
        resultArea.setText(message);
        resultArea.setForeground(error ? DANGER : new Color(15, 23, 42));
        resultArea.setCaretPosition(0);
        resultStateLabel.setText(error ? "Request returned an error" : "Latest server response");
        resultStateLabel.setForeground(error ? DANGER : new Color(51, 65, 85));
    }

    private void handleAsyncFailure(String prefix, Exception ex) {
        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
        showResult(prefix + ": " + cause.getMessage(), true);
        appendActivity(prefix + ": " + cause.getMessage());

        if (cause instanceof IOException) {
            disconnectFromServer(true);
            showResult("The connection was lost. Reconnect and try again.", true);
        }
    }

    private void updateConnectionState(boolean connected) {
        statusValue.setText(connected ? "Connected" : "Disconnected");
        statusValue.setForeground(connected ? SUCCESS : DANGER);
        connectButton.setEnabled(!connected);
        disconnectButton.setEnabled(connected);
        refreshButton.setEnabled(connected);
        emailFullNameButton.setEnabled(connected);
        phoneFullNameButton.setEnabled(connected);
        emailDeptButton.setEnabled(connected);
        phoneDeptButton.setEnabled(connected);
        loadDepartmentButton.setEnabled(connected);
        hostField.setEnabled(!connected);
        portField.setEnabled(!connected);

        if (!connected) {
            allRecordsModel.setRecords(List.of());
            countValue.setText("0 records");
        }
    }

    private void setBusy(boolean busy) {
        setCursor(busy ? java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR)
                : java.awt.Cursor.getDefaultCursor());
        connectButton.setEnabled(!busy && connection == null);
        disconnectButton.setEnabled(!busy && connection != null);
        refreshButton.setEnabled(!busy && connection != null);
        emailFullNameButton.setEnabled(!busy && connection != null);
        phoneFullNameButton.setEnabled(!busy && connection != null);
        emailDeptButton.setEnabled(!busy && connection != null);
        phoneDeptButton.setEnabled(!busy && connection != null);
        loadDepartmentButton.setEnabled(!busy && connection != null);
    }

    private void appendActivity(String message) {
        String timestamp = LocalTime.now().format(TIME_FORMATTER);
        activityArea.append("[" + timestamp + "] " + message + System.lineSeparator());
        activityArea.setCaretPosition(activityArea.getDocument().getLength());
    }

    private void populateFieldsFromSelection() {
        int viewRow = allRecordsTable.getSelectedRow();
        if (viewRow < 0) {
            return;
        }

        int modelRow = allRecordsTable.convertRowIndexToModel(viewRow);
        PersonRecord record = allRecordsModel.getRecordAt(modelRow);
        fullNameFirstField.setText(record.getFirstName());
        fullNameLastField.setText(record.getLastName());
        lastNameDeptField.setText(record.getLastName());
        lookupDepartmentCombo.setSelectedItem(record.getDepartmentNumber());
        departmentFilterCombo.setSelectedItem(record.getDepartmentNumber());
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

    private JTable createTable(DirectoryTableModel model) {
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(28);
        table.setBackground(CARD_BACKGROUND);
        table.setGridColor(new Color(226, 232, 240));
        table.getTableHeader().setFont(new Font("Segoe UI Semibold", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(241, 245, 249));
        table.getTableHeader().setForeground(new Color(15, 23, 42));
        table.setDefaultRenderer(Object.class, new AlternatingTableCellRenderer());
        return table;
    }

    private JComboBox<Integer> createDepartmentComboBox() {
        JComboBox<Integer> comboBox = new JComboBox<>(DepartmentCatalog.departmentNumbers().toArray(new Integer[0]));
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                                   boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Integer departmentNumber) {
                    label.setText(DepartmentCatalog.departmentLabel(departmentNumber));
                }
                return label;
            }
        });
        return comboBox;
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

    private JComponent createSectionHeader(String title, String subtitle) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(createSectionTitle(title));
        panel.add(Box.createVerticalStrut(4));

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(71, 85, 105));
        panel.add(subtitleLabel);
        return panel;
    }

    private JLabel createSectionTitle(String title) {
        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI Semibold", Font.BOLD, 16));
        label.setForeground(new Color(15, 23, 42));
        return label;
    }

    private JPanel createHeading(String title, String subtitle) {
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI Semibold", Font.BOLD, 24));
        titleLabel.setForeground(new Color(15, 23, 42));

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(71, 85, 105));

        heading.add(titleLabel);
        heading.add(Box.createVerticalStrut(4));
        heading.add(subtitleLabel);
        return heading;
    }

    private JPanel createLabeledField(String label, JComponent field) {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setOpaque(false);

        JLabel titleLabel = new JLabel(label);
        titleLabel.setFont(new Font("Segoe UI Semibold", Font.BOLD, 12));
        titleLabel.setForeground(new Color(51, 65, 85));
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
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

    private JScrollPane createWindowScrollPane(JComponent content) {
        JScrollPane scrollPane = new JScrollPane(content,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(FRAME_BACKGROUND);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
        return scrollPane;
    }

    private JScrollPane createContentScrollPane(JComponent content) {
        JScrollPane scrollPane = new JScrollPane(content,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
        return scrollPane;
    }

    private JScrollPane createWorkspaceSectionScrollPane(JComponent content) {
        JScrollPane scrollPane = new JScrollPane(content,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(FRAME_BACKGROUND);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        return scrollPane;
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

    private void styleSoftButton(JButton button) {
        button.setBackground(ACCENT_SOFT);
        button.setForeground(new Color(3, 105, 161));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(8, 16, 8, 16));
    }

    private static final class AlternatingTableCellRenderer extends DefaultTableCellRenderer {
        @Override
        public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                                boolean hasFocus, int row, int column) {
            java.awt.Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (!isSelected) {
                component.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                component.setForeground(new Color(15, 23, 42));
            } else {
                component.setBackground(new Color(186, 230, 253));
                component.setForeground(new Color(3, 105, 161));
            }
            return component;
        }
    }
}
