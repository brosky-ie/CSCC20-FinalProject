package ui;

import dao.PersonnelDAO;
import models.Attendance;
import models.Personnel;
import services.AttendanceService;
import services.SingleShiftPolicy;
import services.SplitShiftPolicy;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Swing UI for recording Time-In/Time-Out and viewing attendance records.
 */
public class AttendanceFrame extends JFrame {

    private final AttendanceService attendanceService;
    private final PersonnelDAO personnelDAO;

    private JComboBox<String> employeeCombo;
    private JComboBox<String> shiftModeCombo;
    private JComboBox<String> viewFilterCombo;
    private JTextField remarksField;
    private JLabel statusLabel;
    private DefaultTableModel tableModel;

    public AttendanceFrame() {
        this.attendanceService = new AttendanceService(new SingleShiftPolicy());
        this.personnelDAO = new PersonnelDAO();

        setTitle("HRIS - Personnel Attendance (Time-In / Time-Out)");
        setSize(950, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        initComponents();
        loadEmployees();
        refreshTable();
    }

    private void initComponents() {
        // Top Control Panel
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        employeeCombo = new JComboBox<>();
        employeeCombo.setPreferredSize(new Dimension(280, 26));
        employeeCombo.addActionListener(e -> refreshTable());

        shiftModeCombo = new JComboBox<>(new String[]{
                "Single Shift (1 per day)",
                "Split Shift (Morning & Afternoon)"
        });
        shiftModeCombo.addActionListener(e -> {
            if (shiftModeCombo.getSelectedIndex() == 0) {
                attendanceService.setShiftPolicy(new SingleShiftPolicy());
            } else {
                attendanceService.setShiftPolicy(new SplitShiftPolicy());
            }
            statusLabel.setText("Shift mode set to: " + attendanceService.getShiftPolicy().getPolicyName());
        });

        row1.add(new JLabel("Employee:"));
        row1.add(employeeCombo);
        row1.add(new JLabel("Shift Policy:"));
        row1.add(shiftModeCombo);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        remarksField = new JTextField(14);
        JButton timeInBtn = new JButton("Time In");
        JButton timeOutBtn = new JButton("Time Out");
        JButton exportBtn = new JButton("Export CSV");

        viewFilterCombo = new JComboBox<>(new String[]{
                "Today's Logs (All Employees)",
                "Selected Employee (All History)"
        });
        viewFilterCombo.addActionListener(e -> refreshTable());

        timeInBtn.addActionListener(e -> handleTimeIn());
        timeOutBtn.addActionListener(e -> handleTimeOut());
        exportBtn.addActionListener(e -> handleExportCsv());

        row2.add(new JLabel("Remarks:"));
        row2.add(remarksField);
        row2.add(timeInBtn);
        row2.add(timeOutBtn);
        row2.add(new JLabel("View:"));
        row2.add(viewFilterCombo);
        row2.add(exportBtn);

        topPanel.add(row1);
        topPanel.add(row2);
        add(topPanel, BorderLayout.NORTH);

        // Center JTable
        String[] columns = {"ID", "Employee No.", "Date", "Session", "Time In", "Time Out", "Duration", "Status", "Remarks"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        table.setRowHeight(24);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Bottom Status Bar
        statusLabel = new JLabel("Ready.");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
        add(statusLabel, BorderLayout.SOUTH);
    }

    private void loadEmployees() {
        try {
            Personnel[] list = personnelDAO.getAll();
            employeeCombo.removeAllItems();
            for (Personnel p : list) {
                employeeCombo.addItem(p.getEmployeeNumber() + " - " + p.getFullName());
            }
        } catch (SQLException ex) {
            statusLabel.setText("Error loading employees: " + ex.getMessage());
        }
    }

    private String getSelectedEmployeeNumber() {
        String selected = (String) employeeCombo.getSelectedItem();
        if (selected == null || !selected.contains(" - ")) {
            return null;
        }
        return selected.split(" - ")[0].trim();
    }

    private void handleTimeIn() {
        String empNo = getSelectedEmployeeNumber();
        if (empNo == null) return;

        try {
            String result = attendanceService.timeIn(empNo, remarksField.getText().trim());
            statusLabel.setText(result);
            remarksField.setText("");
            refreshTable();
        } catch (SQLException ex) {
            statusLabel.setText("Database Error: " + ex.getMessage());
        }
    }

    private void handleTimeOut() {
        String empNo = getSelectedEmployeeNumber();
        if (empNo == null) return;

        try {
            String result = attendanceService.timeOut(empNo);
            statusLabel.setText(result);
            refreshTable();
        } catch (SQLException ex) {
            statusLabel.setText("Database Error: " + ex.getMessage());
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        try {
            Attendance[] records;
            if (viewFilterCombo.getSelectedIndex() == 1 && getSelectedEmployeeNumber() != null) {
                records = attendanceService.getEmployeeHistory(getSelectedEmployeeNumber());
            } else {
                records = attendanceService.getTodaysAttendance();
            }

            for (Attendance a : records) {
                tableModel.addRow(new Object[]{
                        a.getId(),
                        a.getEmployeeNumber(),
                        a.getLogDate(),
                        a.getSession(),
                        a.getFormattedTimeIn(),
                        a.getFormattedTimeOut(),
                        a.getFormattedDuration(),
                        a.getStatus(),
                        a.getRemarks() != null ? a.getRemarks() : ""
                });
            }
        } catch (SQLException ex) {
            statusLabel.setText("Error loading table: " + ex.getMessage());
        }
    }

    private void handleExportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("attendance_" + LocalDate.now() + ".csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                Attendance[] toExport = (viewFilterCombo.getSelectedIndex() == 1 && getSelectedEmployeeNumber() != null)
                        ? attendanceService.getEmployeeHistory(getSelectedEmployeeNumber())
                        : attendanceService.getAllAttendance();

                attendanceService.exportToCsv(toExport, chooser.getSelectedFile().getAbsolutePath());
                statusLabel.setText("Exported " + toExport.length + " records to CSV.");
            } catch (Exception ex) {
                statusLabel.setText("Export failed: " + ex.getMessage());
            }
        }
    }
}