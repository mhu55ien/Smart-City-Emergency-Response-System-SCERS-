package scers.model;

import java.util.ArrayList;
import java.util.List;

public class AmbulanceTeam extends User {
    private static final long serialVersionUID = 1L;

    private int crewSize;
    private Ambulance ambulance;

    public AmbulanceTeam(String userId, String name, String phone, int crewSize) {
        super(userId, name, phone);
        this.crewSize = crewSize;
    }

    public AmbulanceTeam(String userId, String name, String phone, int crewSize, Ambulance ambulance) {
        super(userId, name, phone);
        this.crewSize = crewSize;
        this.ambulance = ambulance;
    }

    public int getCrewSize() {
        return crewSize;
    }

    public void setCrewSize(int crewSize) {
        this.crewSize = crewSize;
    }

    public Ambulance getAmbulance() {
        return ambulance;
    }

    public void setAmbulance(Ambulance ambulance) {
        this.ambulance = ambulance;
    }

    public Emergency viewEmergencyDetails(Emergency e) {
        return e;
    }

    public void updateStatus(Emergency e, EmergencyStatus s) {
        if (e != null && s != null) {
            e.updateStatus(s);
        }
    }

    public void recordAssistance(Emergency e, String notes) {
        if (e == null || notes == null || notes.isBlank()) {
            throw new IllegalArgumentException("Emergency and assistance notes are required.");
        }
        String recordId = "REC-" + (e.getAssistanceRecords().size() + 1);
        AssistanceRecord record = new AssistanceRecord(recordId, notes.trim());
        e.addAssistanceRecord(record);
    }

    public List<Hospital> identifyHospital(Emergency e) {
        return new ArrayList<>();
    }

    public List<Hospital> identifyHospital(Emergency e, List<Hospital> hospitals) {
        List<Hospital> suitable = new ArrayList<>();
        if (hospitals == null) {
            return suitable;
        }
        String emergencyType = (e != null && e.getType() != null) ? e.getType() : "";
        for (Hospital h : hospitals) {
            if (h.hasCapacity()) {
                if (emergencyType.isBlank()
                        || "Unclassified".equalsIgnoreCase(emergencyType)
                        || h.offersSpecialty(emergencyType)) {
                    suitable.add(h);
                }
            }
        }
        if (suitable.isEmpty()) {
            for (Hospital h : hospitals) {
                if (h.hasCapacity()) {
                    suitable.add(h);
                }
            }
        }
        return suitable;
    }

    public Hospital selectHospital(Hospital h) {
        if (h == null) {
            throw new IllegalArgumentException("Hospital cannot be null.");
        }
        if (!h.hasCapacity()) {
            throw new IllegalStateException("Selected hospital has no available capacity.");
        }
        return h;
    }

    public HospitalTransfer transportPatient(Emergency e, Hospital h) {
        if (e == null || h == null) {
            throw new IllegalArgumentException("Emergency and Hospital are required for transfer.");
        }
        selectHospital(h);
        String transferId = "TRF-" + e.getIncidentId();
        HospitalTransfer transfer = new HospitalTransfer(transferId, e, h);
        transfer.completeTransfer();
        e.setHospitalTransfer(transfer);
        return transfer;
    }

    @Override
    public String toString() {
        String ambInfo = (ambulance != null) ? " -> " + ambulance.getAmbulanceId() : "";
        return getName() + " (Crew: " + crewSize + ")" + ambInfo;
    }
}
