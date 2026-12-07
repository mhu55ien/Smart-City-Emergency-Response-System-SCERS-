package scers.gui;

import scers.data.FileDataStore;
import scers.manager.EmergencyManager;
import scers.manager.HospitalManager;
import scers.model.Ambulance;
import scers.model.Hospital;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import java.io.IOException;
import java.util.List;

public class SmartRescueFrame extends JFrame {
    private final EmergencyManager emergencyManager;
    private final HospitalManager hospitalManager;

    public SmartRescueFrame() {
        super("SmartRescue 2027 - Smart City Emergency Response System (SCERS)");
        FileDataStore dataStore = new FileDataStore("data");
        this.emergencyManager = new EmergencyManager(dataStore);
        this.hospitalManager = new HospitalManager(dataStore);

        loadInitialData();

        ReportEmergencyPanel reportPanel = new ReportEmergencyPanel(emergencyManager);
        OperatorConsolePanel operatorPanel = new OperatorConsolePanel(emergencyManager);
        AmbulanceTeamPanel ambulancePanel = new AmbulanceTeamPanel(emergencyManager, hospitalManager);
        HospitalInfoPanel hospitalPanel = new HospitalInfoPanel(hospitalManager);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Emergency Reporting (Witness)", reportPanel);
        tabs.addTab("Operator Console", operatorPanel);
        tabs.addTab("Ambulance Team", ambulancePanel);
        tabs.addTab("Hospital Information", hospitalPanel);

        tabs.addChangeListener(e -> {
            reportPanel.refresh();
            operatorPanel.refresh();
            ambulancePanel.refresh();
            hospitalPanel.refresh();
        });

        setContentPane(tabs);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 620);
        setLocationRelativeTo(null);
    }

    private void loadInitialData() {
        try {
            emergencyManager.loadAll();
            hospitalManager.loadAll();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not load saved data: " + ex.getMessage(),
                    "Data Load Warning", JOptionPane.WARNING_MESSAGE);
        }

        if (emergencyManager.getAllUsers().isEmpty()) {
            emergencyManager.addUser(new scers.model.Witness("WIT-01", "Adam", "555-0101"));
            emergencyManager.addUser(new scers.model.EmergencyOperator("OP-01", "Sarah", "555-0100"));
            emergencyManager.addUser(new scers.model.AmbulanceTeam("TEAM-01", "Alpha Crew", "555-0200", 3));
        }

        if (emergencyManager.getAllAmbulances().isEmpty()) {
            emergencyManager.addAmbulance(new Ambulance("AMB-01", "SC-101"));
            emergencyManager.addAmbulance(new Ambulance("AMB-02", "SC-102"));
            emergencyManager.addAmbulance(new Ambulance("AMB-03", "SC-103"));
        }

        if (hospitalManager.getAllHospitals().isEmpty()) {
            hospitalManager.addHospital(new Hospital("HOSP-01", "City General Hospital",
                    "Downtown", 25, 10, List.of("Trauma", "Cardiology", "Emergency")));
            hospitalManager.addHospital(new Hospital("HOSP-02", "Metro Trauma Center",
                    "North District", 15, 8, List.of("Trauma", "Neurology", "Burns")));
        }
    }
}
