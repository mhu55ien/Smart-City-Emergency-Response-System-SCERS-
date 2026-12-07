package scers.gui;

import scers.manager.EmergencyManager;
import scers.model.Ambulance;
import scers.model.Emergency;
import scers.model.EmergencyOperator;
import scers.model.EmergencyStatus;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.List;

public class OperatorConsolePanel extends JPanel {
    private final EmergencyManager emergencyManager;
    private final EmergencyOperator operator;
    private final DefaultTableModel tableModel;
    private final JTable emergencyTable;
    private final JTextField searchField;
    private final JComboBox<String> typeCombo;
    private final JComboBox<String> severityCombo;
    private final JComboBox<String> ambulanceCombo;
    private final JComboBox<EmergencyStatus> statusCombo;

    public OperatorConsolePanel(EmergencyManager emergencyManager) {
        this.emergencyManager = emergencyManager;
        this.operator = new EmergencyOperator("OP-01", "Sarah", "555-0100");

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Top search bar
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search (ID/Location/Status):"));
        searchField = new JTextField(20);
        JButton searchBtn = new JButton("Search");
        JButton showAllBtn = new JButton("Show All");
        searchBtn.addActionListener(e -> filterTable(searchField.getText().trim()));
        showAllBtn.addActionListener(e -> {
            searchField.setText("");
            refresh();
        });
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(showAllBtn);
        add(searchPanel, BorderLayout.NORTH);

        // Center table
        String[] cols = {"Incident ID", "Location", "Type", "Severity", "Patients", "Status", "Ambulances"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        emergencyTable = new JTable(tableModel);
        emergencyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(emergencyTable), BorderLayout.CENTER);

        // Bottom action controls
        JPanel controlsPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        controlsPanel.setBorder(BorderFactory.createTitledBorder("Operator Actions"));

        JPanel verifyRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        typeCombo = new JComboBox<>(new String[]{"Road Accident", "Medical", "Fire", "Structural", "Other"});
        severityCombo = new JComboBox<>(new String[]{"Low", "Medium", "High", "Critical"});
        JButton verifyBtn = new JButton("Verify & Classify");
        verifyBtn.addActionListener(e -> verifySelected());
        verifyRow.add(new JLabel("Type:"));
        verifyRow.add(typeCombo);
        verifyRow.add(new JLabel("Severity:"));
        verifyRow.add(severityCombo);
        verifyRow.add(verifyBtn);

        JPanel assignRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ambulanceCombo = new JComboBox<>();
        JButton assignBtn = new JButton("Assign Available Ambulance");
        assignBtn.addActionListener(e -> assignSelected());
        assignRow.add(new JLabel("Available Ambulance:"));
        assignRow.add(ambulanceCombo);
        assignRow.add(assignBtn);

        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusCombo = new JComboBox<>(EmergencyStatus.values());
        JButton statusBtn = new JButton("Update Status");
        statusBtn.addActionListener(e -> updateStatusSelected());
        statusRow.add(new JLabel("Status:"));
        statusRow.add(statusCombo);
        statusRow.add(statusBtn);

        controlsPanel.add(verifyRow);
        controlsPanel.add(assignRow);
        controlsPanel.add(statusRow);
        add(controlsPanel, BorderLayout.SOUTH);

        refresh();
    }

    private Emergency getSelectedEmergency() {
        int row = emergencyTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an emergency from the table.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        return emergencyManager.findEmergency(id);
    }

    private void verifySelected() {
        Emergency e = getSelectedEmergency();
        if (e == null) return;
        operator.verifyEmergency(e, (String) typeCombo.getSelectedItem(), (String) severityCombo.getSelectedItem());
        saveAndRefresh();
    }

    private void assignSelected() {
        Emergency e = getSelectedEmergency();
        if (e == null) return;
        String selected = (String) ambulanceCombo.getSelectedItem();
        if (selected == null || selected.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No available ambulances to assign.",
                    "Unavailable", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String ambId = selected.split(" ")[0];
        for (Ambulance a : emergencyManager.getAvailableAmbulances()) {
            if (a.getAmbulanceId().equals(ambId)) {
                operator.assignAmbulance(e, a);
                saveAndRefresh();
                return;
            }
        }
    }

    private void updateStatusSelected() {
        Emergency e = getSelectedEmergency();
        if (e == null) return;
        EmergencyStatus status = (EmergencyStatus) statusCombo.getSelectedItem();
        e.updateStatus(status);
        saveAndRefresh();
    }

    private void saveAndRefresh() {
        try {
            emergencyManager.saveAll();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error saving data: " + ex.getMessage(),
                    "File Error", JOptionPane.ERROR_MESSAGE);
        }
        refresh();
    }

    private void filterTable(String keyword) {
        tableModel.setRowCount(0);
        String lower = keyword.toLowerCase();
        for (Emergency e : emergencyManager.getAllEmergencies()) {
            if (lower.isEmpty()
                    || e.getIncidentId().toLowerCase().contains(lower)
                    || e.getLocation().toLowerCase().contains(lower)
                    || e.getStatus().name().toLowerCase().contains(lower)) {
                addRow(e);
            }
        }
    }

    private void addRow(Emergency e) {
        tableModel.addRow(new Object[]{
                e.getIncidentId(),
                e.getLocation(),
                e.getType(),
                e.getSeverity(),
                e.getNumberOfPatients(),
                e.getStatus(),
                e.getAssignedAmbulances().size()
        });
    }

    public void refresh() {
        filterTable(searchField != null ? searchField.getText().trim() : "");
        ambulanceCombo.removeAllItems();
        List<Ambulance> available = emergencyManager.getAvailableAmbulances();
        for (Ambulance a : available) {
            ambulanceCombo.addItem(a.getAmbulanceId() + " (" + a.getRegistrationNumber() + ")");
        }
    }
}
