package scers.model;

import java.io.Serializable;

public class Ambulance implements Serializable {
    private static final long serialVersionUID = 1L;

    private String ambulanceId;
    private String registrationNumber;
    private boolean available;
    private Emergency currentEmergency;

    public Ambulance(String ambulanceId, String registrationNumber) {
        this.ambulanceId = ambulanceId;
        this.registrationNumber = registrationNumber;
        this.available = true;
    }

    public Ambulance(String ambulanceId, String registrationNumber, boolean available) {
        this.ambulanceId = ambulanceId;
        this.registrationNumber = registrationNumber;
        this.available = available;
    }

    public String getAmbulanceId() {
        return ambulanceId;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
        if (available) {
            this.currentEmergency = null;
        }
    }

    public Emergency getCurrentEmergency() {
        return currentEmergency;
    }

    public void setCurrentEmergency(Emergency currentEmergency) {
        this.currentEmergency = currentEmergency;
    }

    @Override
    public String toString() {
        return ambulanceId + " [" + registrationNumber + "] - " + (available ? "Available" : "Assigned");
    }
}
