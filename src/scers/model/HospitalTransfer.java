package scers.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class HospitalTransfer implements Serializable {
    private static final long serialVersionUID = 1L;

    private String transferId;
    private LocalDateTime transferTime;
    private Emergency emergency;
    private Hospital hospital;

    public HospitalTransfer(String transferId) {
        this.transferId = transferId;
    }

    public HospitalTransfer(String transferId, Emergency emergency, Hospital hospital) {
        this.transferId = transferId;
        this.emergency = emergency;
        this.hospital = hospital;
    }

    public HospitalTransfer(String transferId, LocalDateTime transferTime, Hospital hospital) {
        this.transferId = transferId;
        this.transferTime = transferTime;
        this.hospital = hospital;
    }

    public String getTransferId() {
        return transferId;
    }

    public LocalDateTime getTransferTime() {
        return transferTime;
    }

    public Emergency getEmergency() {
        return emergency;
    }

    public void setEmergency(Emergency emergency) {
        this.emergency = emergency;
    }

    public Hospital getHospital() {
        return hospital;
    }

    public void setHospital(Hospital hospital) {
        this.hospital = hospital;
    }

    public void completeTransfer() {
        this.transferTime = LocalDateTime.now();
        if (emergency != null) {
            emergency.updateStatus(EmergencyStatus.RESOLVED);
        }
    }

    @Override
    public String toString() {
        String hospName = (hospital != null) ? hospital.getName() : "N/A";
        String time = (transferTime != null)
                ? transferTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                : "Pending";
        return transferId + " -> " + hospName + " (" + time + ")";
    }
}
