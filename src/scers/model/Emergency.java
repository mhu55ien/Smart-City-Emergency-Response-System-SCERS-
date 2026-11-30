package scers.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Emergency implements Serializable {
    private static final long serialVersionUID = 1L;

    private String incidentId;
    private String location;
    private LocalDateTime dateTime;
    private String type;
    private String severity;
    private int numberOfPatients;
    private String description;
    private EmergencyStatus status;
    private List<Ambulance> assignedAmbulances;
    private List<Patient> patients;
    private List<AssistanceRecord> assistanceRecords;
    private HospitalTransfer hospitalTransfer;
    private Witness reportedBy;
    private EmergencyOperator verifiedBy;

    public Emergency(String incidentId, String location, String description, int numberOfPatients) {
        this.incidentId = incidentId;
        this.location = location;
        this.dateTime = LocalDateTime.now();
        this.type = "Unclassified";
        this.severity = "Unclassified";
        this.numberOfPatients = numberOfPatients;
        this.description = description;
        this.status = EmergencyStatus.REPORTED;
        this.assignedAmbulances = new ArrayList<>();
        this.patients = new ArrayList<>();
        this.assistanceRecords = new ArrayList<>();
    }

    public Emergency(String incidentId, String location, LocalDateTime dateTime,
                     String type, String severity, int numberOfPatients,
                     String description, EmergencyStatus status) {
        this.incidentId = incidentId;
        this.location = location;
        this.dateTime = dateTime;
        this.type = type;
        this.severity = severity;
        this.numberOfPatients = numberOfPatients;
        this.description = description;
        this.status = status;
        this.assignedAmbulances = new ArrayList<>();
        this.patients = new ArrayList<>();
        this.assistanceRecords = new ArrayList<>();
    }

    public String getIncidentId() {
        return incidentId;
    }

    public String getLocation() {
        return location;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public String getType() {
        return type;
    }

    public String getSeverity() {
        return severity;
    }

    public int getNumberOfPatients() {
        return numberOfPatients;
    }

    public String getDescription() {
        return description;
    }

    public EmergencyStatus getStatus() {
        return status;
    }

    public List<Ambulance> getAssignedAmbulances() {
        return Collections.unmodifiableList(assignedAmbulances);
    }

    public void replaceAssignedAmbulance(int index, Ambulance ambulance) {
        if (index >= 0 && index < assignedAmbulances.size() && ambulance != null) {
            assignedAmbulances.set(index, ambulance);
        }
    }

    public List<Patient> getPatients() {
        return Collections.unmodifiableList(patients);
    }

    public List<AssistanceRecord> getAssistanceRecords() {
        return Collections.unmodifiableList(assistanceRecords);
    }

    public HospitalTransfer getHospitalTransfer() {
        return hospitalTransfer;
    }

    public void setHospitalTransfer(HospitalTransfer hospitalTransfer) {
        this.hospitalTransfer = hospitalTransfer;
    }

    public Witness getReportedBy() {
        return reportedBy;
    }

    public void setReportedBy(Witness reportedBy) {
        this.reportedBy = reportedBy;
    }

    public EmergencyOperator getVerifiedBy() {
        return verifiedBy;
    }

    public void setVerifiedBy(EmergencyOperator verifiedBy) {
        this.verifiedBy = verifiedBy;
    }

    public void verify() {
        this.status = EmergencyStatus.VERIFIED;
    }

    public void classify(String type, String severity) {
        this.type = type;
        this.severity = severity;
    }

    public void addAmbulance(Ambulance a) {
        if (a != null && !assignedAmbulances.contains(a)) {
            assignedAmbulances.add(a);
        }
    }

    public void addPatient(Patient p) {
        if (p != null && !patients.contains(p)) {
            patients.add(p);
            if (patients.size() > numberOfPatients) {
                numberOfPatients = patients.size();
            }
        }
    }

    public void updateStatus(EmergencyStatus status) {
        if (status != null) {
            this.status = status;
        }
    }

    public void addAssistanceRecord(AssistanceRecord r) {
        if (r != null) {
            assistanceRecords.add(r);
        }
    }

    public void close() {
        this.status = EmergencyStatus.CLOSED;
        for (Ambulance a : assignedAmbulances) {
            a.setAvailable(true);
        }
    }

    @Override
    public String toString() {
        return incidentId + " - " + location + " (" + status + ")";
    }
}
