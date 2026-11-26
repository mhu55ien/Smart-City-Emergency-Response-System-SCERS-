package scers.model;

import java.time.LocalDateTime;

public class HospitalTransfer {
    private String transferId;
    private LocalDateTime transferTime;

    public HospitalTransfer(String transferId) {
        this.transferId = transferId;
        this.transferTime = null;
    }

    public HospitalTransfer(String transferId, LocalDateTime transferTime) {
        this.transferId = transferId;
        this.transferTime = transferTime;
    }

    public String getTransferId() {
        return transferId;
    }

    public LocalDateTime getTransferTime() {
        return transferTime;
    }

    public void completeTransfer() {
        this.transferTime = LocalDateTime.now();
    }
}
