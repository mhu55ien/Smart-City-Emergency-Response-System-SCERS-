package scers.gui;

import scers.manager.EmergencyManager;
import scers.manager.HospitalManager;
import scers.model.Ambulance;
import scers.model.AmbulanceTeam;
import scers.model.AssistanceRecord;
import scers.model.Emergency;
import scers.model.EmergencyStatus;
import scers.model.Hospital;
import scers.model.HospitalTransfer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.List;

public class AmbulanceTeamPanel extends JPanel {
    private final EmergencyManager emergencyManager;
    private final HospitalManager hospitalManager;
    private final AmbulanceTeam team;

    private final JComboBox<String> emergencyCombo;
    private final JTextArea detailsArea;
    private final JComboBox<EmergencyStatus> statusCombo;
    private final JTextField assistanceField;
    private final JTextField specialtyField;
    private final JComboBox<String> hospitalCombo;
    private final JComboBox<String> ambulanceAvailCombo;

    public AmbulanceTeamPanel(EmergencyManager emergencyManager, HospitalManager hospitalManager) {
        this.emergencyManager = emergencyManager;
        this.hospitalManager = hospitalManager;
        this.team = new AmbulanceTeam("TEAM-01", "Alpha Crew", "555-0200", 3);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Top: Select Emergency
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        emergencyCombo = new JComboBox<>();
        emergencyCombo.addActionListener(e -> showSelectedDetails());
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refresh());
        topPanel.add(new JLabel("Select Incident:"));
        topPanel.add(emergencyCombo);
        topPanel.add(refreshBtn);
        add(topPanel, BorderLayout.NORTH);

        // Center: Details & Assistance Records
        detailsArea = new JTextArea(12, 40);
        detailsArea.setEditable(false);
        JScrollPane scroll = new JScrollPane(detailsArea);
        scroll.setBorder(BorderFactory.createTitledBorder("Emergency Details & Assistance Records"));
        add(scroll, BorderLayout.CENTER);

        // Bottom: Team Actions
        JPanel actionsPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        actionsPanel.setBorder(BorderFactory.createTitledBorder("Ambulance Team Actions"));

        // Row 1: Update status
        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusCombo = new JComboBox<>(new EmergencyStatus[]{
                EmergencyStatus.RESPONDING, EmergencyStatus.ON_SCENE, EmergencyStatus.RESOLVED, EmergencyStatus.CLOSED
        });
        JButton updateStatusBtn = new JButton("Update Status");
        updateStatusBtn.addActionListener(e -> updateStatus());
        statusRow.add(new JLabel("Emergency Status:"));
        statusRow.add(statusCombo);
        statusRow.add(updateStatusBtn);

        // Row 2: Record assistance
        JPanel assistRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        assistanceField = new JTextField(24);
        JButton recordBtn = new JButton("Record Assistance");
        recordBtn.addActionListener(e -> recordAssistance());
        assistRow.add(new JLabel("Assistance Notes:"));
        assistRow.add(assistanceField);
        assistRow.add(recordBtn);

        // Row 3: Identify & Select Hospital + Transport
        JPanel hospitalRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        specialtyField = new JTextField(12);
        JButton findHospBtn = new JButton("Find Suitable Hospitals");
        findHospBtn.addActionListener(e -> findHospitals());
        hospitalCombo = new JComboBox<>();
        JButton transportBtn = new JButton("Transport Patient");
        transportBtn.addActionListener(e -> transportPatient());
        hospitalRow.add(new JLabel("Specialty:"));
        hospitalRow.add(specialtyField);
        hospitalRow.add(findHospBtn);
        hospitalRow.add(hospitalCombo);
        hospitalRow.add(transportBtn);

        // Row 4: Update ambulance availability
        JPanel availRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ambulanceAvailCombo = new JComboBox<>();
        JButton markAvailBtn = new JButton("Mark Available");
        JButton markBusyBtn = new JButton("Mark Busy");
        markAvailBtn.addActionListener(e -> setAmbulanceAvailability(true));
        markBusyBtn.addActionListener(e -> setAmbulanceAvailability(false));
        availRow.add(new JLabel("Ambulance:"));
        availRow.add(ambulanceAvailCombo);
        availRow.add(markAvailBtn);
        availRow.add(markBusyBtn);

        actionsPanel.add(statusRow);
        actionsPanel.add(assistRow);
        actionsPanel.add(hospitalRow);
        actionsPanel.add(availRow);
        add(actionsPanel, BorderLayout.SOUTH);

        refresh();
    }

    private Emergency getSelectedEmergency() {
        String selected = (String) emergencyCombo.getSelectedItem();
        if (selected == null || selected.isEmpty()) return null;
        String id = selected.split(" ")[0];
        return emergencyManager.findEmergency(id);
    }

    private void showSelectedDetails() {
        Emergency e = getSelectedEmergency();
        if (e == null) {
            detailsArea.setText("No emergency selected.");
            return;
        }
        Emergency details = team.viewEmergencyDetails(e);
        StringBuilder sb = new StringBuilder();
        sb.append("Incident ID: ").append(details.getIncidentId()).append("\n");
        sb.append("Location: ").append(details.getLocation()).append("\n");
        sb.append("Type: ").append(details.getType()).append(" | Severity: ").append(details.getSeverity()).append("\n");
        sb.append("Patients: ").append(details.getNumberOfPatients()).append("\n");
        sb.append("Status: ").append(details.getStatus()).append("\n");
        sb.append("Description: ").append(details.getDescription()).append("\n");
        sb.append("Assigned Ambulances: ").append(details.getAssignedAmbulances().size()).append("\n");
        if (details.getHospitalTransfer() != null) {
            sb.append("Hospital Transfer: ").append(details.getHospitalTransfer().getTransferId())
              .append(" at ").append(details.getHospitalTransfer().getTransferTime()).append("\n");
        }
        sb.append("\n--- Assistance Records ---\n");
        for (AssistanceRecord r : details.getAssistanceRecords()) {
            sb.append("[").append(r.getRecordId()).append("] ").append(r.getDescription())
              .append(" (").append(r.getRecordedAt()).append(")\n");
        }
        detailsArea.setText(sb.toString());
    }

    private void updateStatus() {
        Emergency e = getSelectedEmergency();
        if (e == null) return;
        team.updateStatus(e, (EmergencyStatus) statusCombo.getSelectedItem());
        saveAndRefresh();
    }

    private void recordAssistance() {
        Emergency e = getSelectedEmergency();
        if (e == null) return;
        String notes = assistanceField.getText().trim();
        if (notes.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter assistance notes first.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        team.recordAssistance(e, notes);
        assistanceField.setText("");
        saveAndRefresh();
    }

    private void findHospitals() {
        Emergency e = getSelectedEmergency();
        hospitalCombo.removeAllItems();
        String spec = specialtyField.getText().trim();
        List<Hospital> candidates = spec.isEmpty()
                ? team.identifyHospital(e, hospitalManager.getAllHospitals())
                : hospitalManager.searchBySpecialty(spec);
        for (Hospital h : candidates) {
            if (h.hasCapacity()) {
                hospitalCombo.addItem(h.getHospitalId() + " - " + h.getName() + " (Beds: " + h.getAvailableBeds() + ")");
            }
        }
        if (hospitalCombo.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "No suitable hospitals found with available capacity.",
                    "No Hospitals", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void transportPatient() {
        Emergency e = getSelectedEmergency();
        if (e == null) return;
        String hospItem = (String) hospitalCombo.getSelectedItem();
        if (hospItem == null || hospItem.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Find and select a suitable hospital first.",
                    "No Hospital Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String hospId = hospItem.split(" ")[0];
        Hospital h = hospitalManager.findHospital(hospId);
        if (h == null) return;

        HospitalTransfer transfer = team.transportPatient(e, h);
        JOptionPane.showMessageDialog(this,
                "Patient transported to " + h.getName() + ".\nTransfer ID: " + transfer.getTransferId()
                        + "\nEmergency marked RESOLVED.",
                "Transfer Complete", JOptionPane.INFORMATION_MESSAGE);
        saveAndRefresh();
    }

    private void setAmbulanceAvailability(boolean available) {
        String selected = (String) ambulanceAvailCombo.getSelectedItem();
        if (selected == null) return;
        String ambId = selected.split(" ")[0];
        for (Ambulance a : emergencyManager.getAllAmbulances()) {
            if (a.getAmbulanceId().equals(ambId)) {
                a.setAvailable(available);
                saveAndRefresh();
                return;
            }
        }
    }

    private void saveAndRefresh() {
        try {
            emergencyManager.saveAll();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to save: " + ex.getMessage(),
                    "File Error", JOptionPane.ERROR_MESSAGE);
        }
        refresh();
    }

    public void refresh() {
        Object prev = emergencyCombo.getSelectedItem();
        emergencyCombo.removeAllItems();
        for (Emergency e : emergencyManager.getAllEmergencies()) {
            emergencyCombo.addItem(e.getIncidentId() + " - " + e.getLocation() + " [" + e.getStatus() + "]");
        }
        if (prev != null) {
            emergencyCombo.setSelectedItem(prev);
        }
        ambulanceAvailCombo.removeAllItems();
        for (Ambulance a : emergencyManager.getAllAmbulances()) {
            ambulanceAvailCombo.addItem(a.getAmbulanceId() + " (" + (a.isAvailable() ? "Available" : "Busy") + ")");
        }
        showSelectedDetails();
    }
}
