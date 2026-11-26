package scers.model;

import java.time.LocalDateTime;

public class Emergency {
    private String incidentId;
    private String location;
    private LocalDateTime dateTime;
    private String type;
    private String severity;
    private int numberOfPatients;
    private String description;
    private EmergencyStatus status;

    public Emergency(String incidentId, String location, String description, int numberOfPatients) {
        this.incidentId = incidentId;
        this.location = location;
        this.dateTime = LocalDateTime.now();
        this.type = "Unclassified";
        this.severity = "Unclassified";
        this.numberOfPatients = numberOfPatients;
        this.description = description;
        this.status = EmergencyStatus.REPORTED;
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

    public void verify() {
        this.status = EmergencyStatus.VERIFIED;
    }

    public void classify(String type, String severity) {
        this.type = type;
        this.severity = severity;
    }

    public void updateStatus(EmergencyStatus status) {
        this.status = status;
    }

    public void close() {
        this.status = EmergencyStatus.CLOSED;
    }
}
