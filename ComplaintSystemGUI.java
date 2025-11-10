import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.io.FileWriter;
import java.io.IOException;

public class ComplaintSystemGUI {

    private JFrame frame;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private ComplaintsManager manager = new ComplaintsManager();

    // 🔒 Set admin password here
    private static final String ADMIN_PASSWORD = "somaiya123";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ComplaintSystemGUI().createAndShowGUI());
    }

    // ---------------- GUI Setup ----------------
    public void createAndShowGUI() {
        frame = new JFrame("Complaint Management System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(mainMenuPanel(), "MAIN_MENU");
        mainPanel.add(submitComplaintPanel(), "SUBMIT");
        mainPanel.add(adminDashboardPanel(), "ADMIN");

        frame.add(mainPanel);
        frame.setVisible(true);
    }

    // ---------------- Main Menu ----------------
    private JPanel mainMenuPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Complaint Management System", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        panel.add(title, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(3, 1, 10, 10));
        JButton submitBtn = new JButton("Submit New Complaint");
        JButton adminBtn = new JButton("Admin Dashboard");
        JButton exitBtn = new JButton("Exit");

        submitBtn.addActionListener(e -> cardLayout.show(mainPanel, "SUBMIT"));

        // 🔒 Password-protected Admin Dashboard
        adminBtn.addActionListener(e -> {
            JPasswordField passwordField = new JPasswordField();
            int option = JOptionPane.showConfirmDialog(
                    frame,
                    passwordField,
                    "Enter Admin Password:",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (option == JOptionPane.OK_OPTION) {
                String enteredPassword = new String(passwordField.getPassword());
                if (enteredPassword.equals(ADMIN_PASSWORD)) {
                    cardLayout.show(mainPanel, "ADMIN");
                } else {
                    JOptionPane.showMessageDialog(frame, "Access Denied! Incorrect Password.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        exitBtn.addActionListener(e -> System.exit(0));

        buttons.add(submitBtn);
        buttons.add(adminBtn);
        buttons.add(exitBtn);

        panel.add(buttons, BorderLayout.CENTER);
        return panel;
    }

    // ---------------- Submit Complaint ----------------
    private JPanel submitComplaintPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 80, 40, 80));

        JLabel titleLbl = new JLabel("Complaint Title:");
        JTextField titleField = new JTextField();

        JLabel descLbl = new JLabel("Description:");
        JTextArea descArea = new JTextArea(3, 20);

        JLabel emailLbl = new JLabel("Your Email:");
        JTextField emailField = new JTextField();

        JButton submitBtn = new JButton("Submit");
        JButton backBtn = new JButton("Back");

        submitBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String desc = descArea.getText().trim();
            String email = emailField.getText().trim();

            if (title.isEmpty() || desc.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // ✅ Email validation
            if (!email.toLowerCase().endsWith("@somaiya.edu")) {
                JOptionPane.showMessageDialog(frame,
                        "Please enter a valid Somaiya email (must end with @somaiya.edu)",
                        "Invalid Email", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Complaint c = new Complaint(title, desc, email);
            manager.addComplaint(c);
            JOptionPane.showMessageDialog(frame,
                    "Complaint Submitted!\nTracking ID: " + c.id,
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            titleField.setText("");
            descArea.setText("");
            emailField.setText("");
        });

        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "MAIN_MENU"));

        panel.add(titleLbl);
        panel.add(titleField);
        panel.add(descLbl);
        panel.add(new JScrollPane(descArea));
        panel.add(emailLbl);
        panel.add(emailField);
        panel.add(new JLabel());
        panel.add(submitBtn);
        panel.add(new JLabel());
        panel.add(backBtn);

        return panel;
    }

    // ---------------- Admin Dashboard ----------------
    private JPanel adminDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = {"ID", "Title", "Status", "Assigned To", "Email"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);

        JButton refreshBtn = new JButton("Refresh");
        JButton viewBtn = new JButton("View / Update");
        JButton exportBtn = new JButton("Export CSV");
        JButton backBtn = new JButton("Back");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(refreshBtn);
        buttonPanel.add(viewBtn);
        buttonPanel.add(exportBtn);
        buttonPanel.add(backBtn);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        // Refresh data
        refreshBtn.addActionListener(e -> {
            tableModel.setRowCount(0);
            for (Complaint c : manager.getAllComplaints()) {
                tableModel.addRow(new Object[]{c.id, c.title, c.status, c.assignedTo, c.submitterEmail});
            }
        });

        // View & Update Complaint
        viewBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(frame, "Select a complaint first!", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String id = (String) tableModel.getValueAt(row, 0);
            Complaint c = manager.getComplaintById(id);
            if (c == null) return;

            showUpdateDialog(c);
        });

        // Export to CSV
        exportBtn.addActionListener(e -> manager.exportToCsv());

        // Back
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "MAIN_MENU"));

        return panel;
    }

    // ---------------- Update Complaint Dialog ----------------
    private void showUpdateDialog(Complaint c) {
        JDialog dialog = new JDialog(frame, "Update Complaint: " + c.id, true);
        dialog.setSize(500, 400);
        dialog.setLayout(new GridLayout(6, 2, 10, 10));

        JLabel statusLbl = new JLabel("Status:");
        JComboBox<String> statusBox = new JComboBox<>(manager.getStatuses());
        statusBox.setSelectedItem(c.status);

        JLabel assignLbl = new JLabel("Assign To:");
        JComboBox<String> assignBox = new JComboBox<>(manager.getAdminUsers());
        assignBox.insertItemAt("Unassigned", 0);
        assignBox.setSelectedItem(c.assignedTo.equals("Unassigned") ? "Unassigned" : c.assignedTo);

        JLabel logLbl = new JLabel("Add Log:");
        JTextArea logArea = new JTextArea(3, 20);

        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");

        saveBtn.addActionListener(e -> {
            String newStatus = (String) statusBox.getSelectedItem();
            String newAssign = (String) assignBox.getSelectedItem();
            String log = logArea.getText();

            manager.updateComplaint(c, newStatus, newAssign, log);
            JOptionPane.showMessageDialog(dialog, "Complaint updated successfully!");
            dialog.dispose();
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.add(statusLbl);
        dialog.add(statusBox);
        dialog.add(assignLbl);
        dialog.add(assignBox);
        dialog.add(logLbl);
        dialog.add(new JScrollPane(logArea));
        dialog.add(new JLabel());
        dialog.add(saveBtn);
        dialog.add(new JLabel());
        dialog.add(cancelBtn);

        dialog.setVisible(true);
    }

    // ---------------- Backend ----------------
    static class Complaint {
        final String id;
        String title, description, submitterEmail, status, assignedTo, activityLog;
        final LocalDateTime createdAt;
        LocalDateTime lastUpdated;
        static final DateTimeFormatter F = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        public Complaint(String t, String d, String e) {
            // ✅ Time-based ID
            String timeId = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
            id = "CMP-" + timeId;

            title = t;
            description = d;
            submitterEmail = e;
            status = "New";
            assignedTo = "Unassigned";
            activityLog = "[" + LocalDateTime.now().format(F) + "] Complaint submitted by " + e + ".\n";
            createdAt = LocalDateTime.now();
            lastUpdated = createdAt;
        }

        public String toCsvRow() {
            return String.join(",", id, "\"" + title + "\"", "\"" + description + "\"", submitterEmail,
                    status, assignedTo, createdAt.format(F), lastUpdated.format(F));
        }
    }

    static class ComplaintsManager {
        private final List<Complaint> complaints = new ArrayList<>();
        private final String[] admins = {"Bhumika Rawal", "Shakti Moopanar", "Prayag Maladkar"};
        private final String[] statuses = {"New", "In Progress", "Resolved", "Closed"};

        public void addComplaint(Complaint c) { complaints.add(c); }
        public List<Complaint> getAllComplaints() { return complaints; }
        public Complaint getComplaintById(String id) {
            return complaints.stream().filter(x -> x.id.equals(id)).findFirst().orElse(null);
        }
        public String[] getAdminUsers() { return admins; }
        public String[] getStatuses() { return statuses; }

        public void updateComplaint(Complaint c, String s, String a, String log) {
            c.status = s;
            c.assignedTo = a;
            if (!log.isEmpty())
                c.activityLog += "[" + LocalDateTime.now().format(Complaint.F) + "] " + log + "\n";
            c.lastUpdated = LocalDateTime.now();
        }

        public void exportToCsv() {
            String filename = "complaints_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv";
            try (FileWriter fw = new FileWriter(filename)) {
                fw.write("ID,Title,Description,Email,Status,Assigned,Created,Updated\n");
                for (Complaint c : complaints) fw.write(c.toCsvRow() + "\n");
                JOptionPane.showMessageDialog(null, "Data exported to " + filename);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Export failed: " + e.getMessage());
            }
        }
    }
}
