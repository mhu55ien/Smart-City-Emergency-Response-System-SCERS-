package scers.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Hospital implements Serializable {
    private static final long serialVersionUID = 1L;

    private String hospitalId;
    private String name;
    private String location;
    private int availableBeds;
    private int emergencyCapacity;
    private List<String> specialties;

    public Hospital(String hospitalId, String name, String location,
                    int availableBeds, int emergencyCapacity, List<String> specialties) {
        this.hospitalId = hospitalId;
        this.name = name;
        this.location = location;
        this.availableBeds = availableBeds;
        this.emergencyCapacity = emergencyCapacity;
        this.specialties = (specialties != null) ? new ArrayList<>(specialties) : new ArrayList<>();
    }

    public String getHospitalId() {
        return hospitalId;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public int getAvailableBeds() {
        return availableBeds;
    }

    public int getEmergencyCapacity() {
        return emergencyCapacity;
    }

    public List<String> getSpecialties() {
        return Collections.unmodifiableList(specialties);
    }

    public void addSpecialty(String specialty) {
        if (specialty != null && !specialty.isBlank() && !offersSpecialty(specialty)) {
            this.specialties.add(specialty.trim());
        }
    }

    public void updateAvailability(int beds, int capacity) {
        this.availableBeds = Math.max(0, beds);
        this.emergencyCapacity = Math.max(0, capacity);
    }

    public boolean hasCapacity() {
        return availableBeds > 0 && emergencyCapacity > 0;
    }

    public boolean offersSpecialty(String specialty) {
        if (specialty == null || specialty.isBlank()) {
            return false;
        }
        String needle = specialty.trim().toLowerCase();
        for (String s : specialties) {
            if (s.equalsIgnoreCase(needle) || s.toLowerCase().contains(needle) || needle.contains(s.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        return name + " (" + hospitalId + ") - Beds: " + availableBeds + ", Cap: " + emergencyCapacity;
    }
}
