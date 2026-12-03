package com.fitpulse.ui;

import com.fitpulse.Config;
import com.fitpulse.model.*;
import com.fitpulse.service.AttendanceManager;
import com.fitpulse.service.GymManager;
import com.fitpulse.service.PaymentManager;
import com.fitpulse.util.AlertSound;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

/**
 * FitPulseGUI - Desktop Graphical User Interface (Swing)
 * Matches the proposal requirement for a desktop GUI.
 * Uses the same service/model layer as the console version.
 */
public class FitPulseGUI extends JFrame {

    private final GymManager gymManager;
    private final PaymentManager paymentManager;
    private final AttendanceManager attendanceManager;

    private JTextArea outputArea;
    private JTable memberTable;
    private DefaultTableModel tableModel;

    public FitPulseGUI() {
        gymManager = new GymManager();
        paymentManager = new PaymentManager(gymManager);
        attendanceManager = new AttendanceManager(gymManager);

        setTitle(Config.APP_NAME);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        buildHeader();
        buildCenter();
        buildButtonPanel();
        refreshMemberTable();

        setVisible(true);
        if (!gymManager.getExpiringMembers().isEmpty()) {
            AlertSound.beep(2); // startup warning: someone is due soon / expired
        }
    }

    private void buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(25, 55, 95));
        header.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel(Config.APP_NAME);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        JLabel tagline = new JLabel(Config.APP_TAGLINE);
        tagline.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tagline.setForeground(new Color(180, 200, 230));

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false);
        textPanel.add(title);
        textPanel.add(tagline);

        header.add(textPanel, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);
    }

    private void buildCenter() {
        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setBorder(new EmptyBorder(10, 15, 10, 15));

        // Member table
        String[] columns = {"ID", "Name", "Tier", "Expiration", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        memberTable = new JTable(tableModel);
        memberTable.setRowHeight(24);
        memberTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        JScrollPane tableScroll = new JScrollPane(memberTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Members"));

        // Output / results area
        outputArea = new JTextArea(10, 40);
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        outputArea.setLineWrap(false);
        JScrollPane outputScroll = new JScrollPane(outputArea);
        outputScroll.setBorder(BorderFactory.createTitledBorder("System Output"));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableScroll, outputScroll);
        split.setResizeWeight(0.45);
        center.add(split, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);
    }

    private void buildButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panel.setBorder(new EmptyBorder(5, 10, 15, 10));

        // Buttons matching proposal menu 1-5 (+ Edit extra)
        panel.add(createButton("1. Register Member", this::onRegister));
        panel.add(createButton("2. Check-In", this::onCheckIn));
        panel.add(createButton("3. Process Payment", this::onPayment));
        panel.add(createButton("4. View Alerts", this::onAlerts));
        panel.add(createButton("Edit / Delete", this::onEdit));
        panel.add(createButton("Refresh List", e -> {
            refreshMemberTable();
            log("Member list refreshed.");
        }));
        panel.add(createButton("Exit", e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Exit FitPulse?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                System.exit(0);
            }
        }));

        add(panel, BorderLayout.SOUTH);
    }

    private JButton createButton(String text, java.awt.event.ActionListener action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btn.setFocusPainted(false);
        btn.addActionListener(action);
        return btn;
    }

    private void log(String message) {
        outputArea.append(message + "\n");
        outputArea.setCaretPosition(outputArea.getDocument().getLength());
    }

    private void clearOutput() {
        outputArea.setText("");
    }

    private void refreshMemberTable() {
        tableModel.setRowCount(0);
        for (GymMember m : gymManager.getAllMembers()) {
            tableModel.addRow(new Object[]{
                    m.getMemberId(),
                    m.getName(),
                    m.getMembershipTier(),
                    m.getExpirationDateFormatted(),
                    m.getStatus()
            });
        }
    }

    // =================================================================
    // 1. Register New Member
    // =================================================================
    private void onRegister(java.awt.event.ActionEvent e) {
        JTextField idField = new JTextField(12);
        JTextField nameField = new JTextField(20);
        JComboBox<String> tierBox = new JComboBox<>(new String[]{
                "Regular (P1,500)", "VIP (P3,000)", "Student (P1,000)"
        });
        JTextField schoolField = new JTextField(15);
        schoolField.setEnabled(false);

        tierBox.addActionListener(ev -> {
            schoolField.setEnabled(tierBox.getSelectedIndex() == 2);
        });

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(new EmptyBorder(10, 10, 10, 10));
        form.add(new JLabel("Member ID:"));
        form.add(idField);
        form.add(new JLabel("Full Name:"));
        form.add(nameField);
        form.add(new JLabel("Membership Tier:"));
        form.add(tierBox);
        form.add(new JLabel("School ID (Student only):"));
        form.add(schoolField);

        int result = JOptionPane.showConfirmDialog(this, form,
                "Register New Member", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) return;

        String id = idField.getText().trim().toUpperCase();
        String name = nameField.getText().trim();

        if (id.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID and Name are required.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (gymManager.findMemberById(id) != null) {
            JOptionPane.showMessageDialog(this, "Member ID already exists.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        GymMember member;
        int tier = tierBox.getSelectedIndex();
        if (tier == 0) {
            member = new RegularMember(id, name);
        } else if (tier == 1) {
            member = new VIPMember(id, name, true);
        } else {
            String schoolId = schoolField.getText().trim();
            if (schoolId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "School ID is required for Student tier.",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            member = new StudentMember(id, name, schoolId);
        }

        member.setExpirationDate(LocalDate.now().plusDays(Config.DEFAULT_MEMBERSHIP_DAYS));
        member.setStatus("ACTIVE");

        if (gymManager.addMember(member)) {
            clearOutput();
            log("[OK] Member registered successfully!");
            log("    ID   : " + member.getMemberId());
            log("    Name : " + member.getName());
            log("    Tier : " + member.getMembershipTier());
            log(String.format("    Monthly Dues: P%,.2f", member.calculateMonthlyDues()));
            log("    Expiration: " + member.getExpirationDateFormatted());
            refreshMemberTable();
            JOptionPane.showMessageDialog(this, "Member registered successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to register member.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =================================================================
    // 2. Process Check-In
    // =================================================================
    private void onCheckIn(java.awt.event.ActionEvent e) {
        JTextField idField = new JTextField(12);
        JTextField timeField = new JTextField("10:30 AM", 12);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(new EmptyBorder(10, 10, 10, 10));
        form.add(new JLabel("Member ID:"));
        form.add(idField);
        form.add(new JLabel("Check-in Time (e.g. 10:30 AM):"));
        form.add(timeField);

        int result = JOptionPane.showConfirmDialog(this, form,
                "Member Check-In Verification", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        String id = idField.getText().trim().toUpperCase();
        String time = timeField.getText().trim();

        if (id.isEmpty() || time.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID and Time are required.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        clearOutput();
        log("========== MEMBER CHECK-IN VERIFICATION ==========");
        log("Checking Member Database...");
        log("--------------------------------------------------");

        GymMember member = gymManager.findMemberById(id);
        if (member == null) {
            log("[ ] ID Found: NOT FOUND");
            log("");
            log("CHECK-IN RESULT");
            log("--------------------------------------------------");
            log("Status: ACCESS DENIED");
            log("Reason: Member ID does not exist.");
            log("==================================================");
            return;
        }

        member.refreshStatusFromDate();
        boolean offPeak = member.isOffPeak(time);

        log(String.format("[OK] ID Found: %s (%s - %s Member)",
                member.getMemberId(), member.getName(), member.getMembershipTier()));
        log("[OK] Subscription Status: " + member.getStatus());
        log(String.format("[OK] Time Verification: %s %s",
                time, offPeak ? "(Off-Peak Hour Detected)" : "(Peak Hour)"));

        Attendance att = attendanceManager.processCheckIn(id, time);

        log("");
        log("CHECK-IN RESULT");
        log("--------------------------------------------------");
        log("Status: " + (att.isGranted() ? "ACCESS GRANTED" : "ACCESS DENIED"));
        AlertSound.beepForStatus(member.getStatus());

        if (att.isGranted()) {
            log("Welcome back, " + member.getName() + "!");
            if (offPeak) {
                log("");
                log("* NOTE: 10% Off-Peak Discount applied to your next renewal!");
            }
        } else {
            log("ACCESS DENIED - Membership is " + member.getStatus());
        }
        log("==================================================");
        refreshMemberTable();
    }

    // =================================================================
    // 3. Process Payment
    // =================================================================
    private void onPayment(java.awt.event.ActionEvent e) {
        JTextField idField = new JTextField(12);
        JTextField timeField = new JTextField("09:15 AM", 12);
        JTextField cashField = new JTextField(12);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(new EmptyBorder(10, 10, 10, 10));
        form.add(new JLabel("Member ID:"));
        form.add(idField);
        form.add(new JLabel("Time for discount check:"));
        form.add(timeField);
        form.add(new JLabel("Cash Payment (P):"));
        form.add(cashField);

        int result = JOptionPane.showConfirmDialog(this, form,
                "Process Payment & Monthly Dues", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        String id = idField.getText().trim().toUpperCase();
        String time = timeField.getText().trim();
        String cashStr = cashField.getText().trim().replace(",", "");

        GymMember member = gymManager.findMemberById(id);
        if (member == null) {
            JOptionPane.showMessageDialog(this, "Member not found.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double cash;
        try {
            cash = Double.parseDouble(cashStr);
            if (cash < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid cash amount.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double baseFee = member.calculateMonthlyDues();
        double discount = member.applyOffPeakDiscount(baseFee, time);
        double total = baseFee - discount;

        clearOutput();
        log("========== PROCESS PAYMENT & MONTHLY DUES ==========");
        log(String.format("Member: %s (%s)", member.getName(), member.getMembershipTier()));
        log(String.format("Base Monthly Fee: P%,.2f", baseFee));
        if (discount > 0) {
            log(String.format("Off-Peak Discount Applied: -P%,.2f", discount));
        }
        log(String.format("Total Amount Due: P%,.2f", total));
        log("");

        Payment payment = paymentManager.processPayment(id, cash, time);
        if (payment == null) {
            log(String.format("[!] Insufficient payment. Total dues: P%,.2f", total));
        } else {
            log(payment.toReceipt());
            refreshMemberTable();
        }
    }

    // =================================================================
    // 4. View Expiring & Overdue Members
    // =================================================================
    private void onAlerts(java.awt.event.ActionEvent e) {
        clearOutput();
        log("========== SYSTEM EXPIRATION & DUES ALERTS ==========");
        log("--------------------------------------------------");
        log(String.format("%-6s | %-15s | %-8s | %-12s | %s",
                "ID", "Name", "Tier", "Expiration", "Status"));
        log("--------------------------------------------------");

        int expiredCount = 0;
        int dueSoonCount = 0;

        for (GymMember m : gymManager.getAllMembers()) {
            log(m.toString());
            if ("EXPIRED".equalsIgnoreCase(m.getStatus())) expiredCount++;
            if ("DUE SOON".equalsIgnoreCase(m.getStatus())) dueSoonCount++;
        }

        log("--------------------------------------------------");
        log("[!] Total Expired Members: " + expiredCount);
        log("[!] Members Due for Renewal: " + dueSoonCount);
        log("==================================================");
        if (expiredCount > 0) AlertSound.beep(3);
        else if (dueSoonCount > 0) AlertSound.beep(2);
        refreshMemberTable();
    }

    // =================================================================
    // Edit / Delete Member (extra)
    // =================================================================
    private void onEdit(java.awt.event.ActionEvent e) {
        String id = JOptionPane.showInputDialog(this, "Enter Member ID to edit:",
                "Edit / Manage Member", JOptionPane.QUESTION_MESSAGE);
        if (id == null || id.trim().isEmpty()) return;
        id = id.trim().toUpperCase();

        GymMember member = gymManager.findMemberById(id);
        if (member == null) {
            JOptionPane.showMessageDialog(this, "Member not found.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String[] options = {"Change Name", "Change Status", "Delete Member", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this,
                "Member: " + member.getName() + " (" + member.getMemberId() + ")\n"
                        + "Tier: " + member.getMembershipTier() + " | Status: " + member.getStatus(),
                "Edit / Manage Member",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);

        switch (choice) {
            case 0 -> { // Change name
                String newName = JOptionPane.showInputDialog(this, "Enter new name:", member.getName());
                if (newName != null && !newName.trim().isEmpty()) {
                    if (gymManager.updateMemberName(id, newName.trim())) {
                        log("[OK] Name updated to: " + newName.trim());
                        refreshMemberTable();
                    }
                }
            }
            case 1 -> { // Change status
                String[] statuses = {"ACTIVE", "EXPIRED", "DUE SOON"};
                String status = (String) JOptionPane.showInputDialog(this, "Select status:",
                        "Change Status", JOptionPane.QUESTION_MESSAGE, null, statuses, member.getStatus());
                if (status != null && gymManager.updateMemberStatus(id, status)) {
                    log("[OK] Status updated to: " + status
                            + " (expiration set to " + member.getExpirationDateFormatted() + ")");
                    AlertSound.beepForStatus(status);
                    refreshMemberTable();
                }
            }
            case 2 -> { // Delete
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Delete member " + id + " (" + member.getName() + ")?",
                        "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (confirm == JOptionPane.YES_OPTION) {
                    if (gymManager.deleteMember(id)) {
                        log("[OK] Member " + id + " has been deleted.");
                        refreshMemberTable();
                    }
                }
            }
            default -> { /* cancel */ }
        }
    }

    // =================================================================
    // Entry point for GUI
    // =================================================================
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(FitPulseGUI::new);
    }
}
