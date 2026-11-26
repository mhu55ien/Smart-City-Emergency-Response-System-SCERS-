package scers.model;

public class Ambulance {
    private String ambulanceId;
    private String registrationNumber;
    private boolean available;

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
    }
}
