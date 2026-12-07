package scers.gui;

import scers.manager.HospitalManager;
import scers.model.Hospital;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class HospitalInfoPanel extends JPanel {
    private final HospitalManager hospitalManager;
    private final DefaultTableModel tableModel;
    private final JTable hospitalTable;
    private final JTextField searchSpecialtyField;
    private final JTextField idField;
    private final JTextField nameField;
    private final JTextField locationField;
    private final JSpinner bedsSpinner;
    private final JSpinner capacitySpinner;
    private final JTextField specialtiesField;

    public HospitalInfoPanel(HospitalManager hospitalManager) {
        this.hospitalManager = hospitalManager;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Top search bar
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchSpecialtyField = new JTextField(18);
        JButton searchBtn = new JButton("Search by Specialty");
        JButton showAllBtn = new JButton("Show All");
        searchBtn.addActionListener(e -> filterBySpecialty(searchSpecialtyField.getText().trim()));
        showAllBtn.addActionListener(e -> {
            searchSpecialtyField.setText("");
            refresh();
        });
        searchPanel.add(new JLabel("Specialty:"));
        searchPanel.add(searchSpecialtyField);
        searchPanel.add(searchBtn);
        searchPanel.add(showAllBtn);
        add(searchPanel, BorderLayout.NORTH);

        // Center table
        String[] cols = {"Hospital ID", "Name", "Location", "Available Beds", "Emergency Capacity", "Specialties"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        hospitalTable = new JTable(tableModel);
        hospitalTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(hospitalTable), BorderLayout.CENTER);

        // Bottom: Add or Update Hospital
        JPanel formPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Manage Hospital Information"));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        idField = new JTextField(8);
        nameField = new JTextField(14);
        locationField = new JTextField(14);
        row1.add(new JLabel("ID:"));
        row1.add(idField);
        row1.add(new JLabel("Name:"));
        row1.add(nameField);
        row1.add(new JLabel("Location:"));
        row1.add(locationField);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bedsSpinner = new JSpinner(new SpinnerNumberModel(10, 0, 1000, 1));
        capacitySpinner = new JSpinner(new SpinnerNumberModel(5, 0, 500, 1));
        specialtiesField = new JTextField(20);
        row2.add(new JLabel("Beds:"));
        row2.add(bedsSpinner);
        row2.add(new JLabel("Capacity:"));
        row2.add(capacitySpinner);
        row2.add(new JLabel("Specialties (comma-sep):"));
        row2.add(specialtiesField);

        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("Add Hospital");
        JButton updateAvailBtn = new JButton("Update Selected Availability");
        addBtn.addActionListener(e -> addHospital());
        updateAvailBtn.addActionListener(e -> updateSelectedAvailability());
        row3.add(addBtn);
        row3.add(updateAvailBtn);

        formPanel.add(row1);
        formPanel.add(row2);
        formPanel.add(row3);
        add(formPanel, BorderLayout.SOUTH);

        refresh();
    }

    private void addHospital() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String loc = locationField.getText().trim();
        int beds = (Integer) bedsSpinner.getValue();
        int cap = (Integer) capacitySpinner.getValue();
        List<String> specs = Arrays.stream(specialtiesField.getText().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();

        if (id.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hospital ID and Name are required.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        hospitalManager.addHospital(new Hospital(id, name, loc, beds, cap, specs));
        idField.setText("");
        nameField.setText("");
        locationField.setText("");
        specialtiesField.setText("");
        saveAndRefresh();
    }

    private void updateSelectedAvailability() {
        int row = hospitalTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a hospital from the table first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        Hospital h = hospitalManager.findHospital(id);
        if (h != null) {
            h.updateAvailability((Integer) bedsSpinner.getValue(), (Integer) capacitySpinner.getValue());
            saveAndRefresh();
        }
    }

    private void saveAndRefresh() {
        try {
            hospitalManager.saveAll();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to save hospitals: " + ex.getMessage(),
                    "File Error", JOptionPane.ERROR_MESSAGE);
        }
        refresh();
    }

    private void filterBySpecialty(String specialty) {
        tableModel.setRowCount(0);
        List<Hospital> list = specialty.isEmpty()
                ? hospitalManager.getAllHospitals()
                : hospitalManager.searchBySpecialty(specialty);
        for (Hospital h : list) {
            tableModel.addRow(new Object[]{
                    h.getHospitalId(),
                    h.getName(),
                    h.getLocation(),
                    h.getAvailableBeds(),
                    h.getEmergencyCapacity(),
                    String.join(", ", h.getSpecialties())
            });
        }
    }

    public void refresh() {
        filterBySpecialty(searchSpecialtyField != null ? searchSpecialtyField.getText().trim() : "");
    }
}
