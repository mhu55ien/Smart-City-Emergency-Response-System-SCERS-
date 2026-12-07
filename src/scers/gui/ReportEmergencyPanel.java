package scers.gui;

import scers.manager.EmergencyManager;
import scers.model.Emergency;
import scers.model.Witness;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;

public class ReportEmergencyPanel extends JPanel {
    private final EmergencyManager emergencyManager;
    private final JTextField witnessNameField;
    private final JTextField witnessPhoneField;
    private final JTextField locationField;
    private final JSpinner patientsSpinner;
    private final JTextArea descriptionArea;
    private final DefaultTableModel tableModel;

    public ReportEmergencyPanel(EmergencyManager emergencyManager) {
        this.emergencyManager = emergencyManager;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Report New Emergency (Witness)"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        witnessNameField = new JTextField(20);
        witnessPhoneField = new JTextField(20);
        locationField = new JTextField(20);
        patientsSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 500, 1));
        descriptionArea = new JTextArea(3, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        int row = 0;
        addField(formPanel, gbc, row++, "Witness Name:", witnessNameField);
        addField(formPanel, gbc, row++, "Phone:", witnessPhoneField);
        addField(formPanel, gbc, row++, "Location:", locationField);
        addField(formPanel, gbc, row++, "Number of Injured:", patientsSpinner);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(new JLabel("Description:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(new JScrollPane(descriptionArea), gbc);

        JButton submitBtn = new JButton("Submit Emergency Report");
        submitBtn.addActionListener(e -> submitReport());
        gbc.gridx = 1;
        gbc.gridy = row + 1;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(submitBtn, gbc);

        add(formPanel, BorderLayout.NORTH);

        String[] cols = {"Incident ID", "Location", "Patients", "Status", "Description"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Reported Emergencies"));
        add(tableScroll, BorderLayout.CENTER);

        refresh();
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(comp, gbc);
    }

    private void submitReport() {
        String name = witnessNameField.getText().trim();
        String phone = witnessPhoneField.getText().trim();
        String location = locationField.getText().trim();
        String description = descriptionArea.getText().trim();
        int patients = (Integer) patientsSpinner.getValue();

        if (location.isEmpty() || description.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both location and description.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Witness witness = new Witness("WIT-" + System.currentTimeMillis() % 10000,
                name.isEmpty() ? "Anonymous" : name,
                phone.isEmpty() ? "N/A" : phone);
        String id = emergencyManager.generateIncidentId();
        Emergency created = witness.reportEmergency(id, location, description, patients);
        emergencyManager.addUser(witness);
        emergencyManager.addEmergency(created);

        JOptionPane.showMessageDialog(this,
                "Emergency reported successfully!\nIncident ID: " + created.getIncidentId()
                        + "\nReporter: " + witness.getName(),
                "Report Submitted", JOptionPane.INFORMATION_MESSAGE);

        try {
            emergencyManager.saveAll();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to save emergency data: " + ex.getMessage(),
                    "File Error", JOptionPane.ERROR_MESSAGE);
        }

        locationField.setText("");
        descriptionArea.setText("");
        patientsSpinner.setValue(1);
        refresh();
    }

    public void refresh() {
        tableModel.setRowCount(0);
        for (Emergency e : emergencyManager.getAllEmergencies()) {
            tableModel.addRow(new Object[]{
                    e.getIncidentId(),
                    e.getLocation(),
                    e.getNumberOfPatients(),
                    e.getStatus(),
                    e.getDescription()
            });
        }
    }
}
