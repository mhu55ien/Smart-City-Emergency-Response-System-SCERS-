package scers.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Hospital {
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
            this.specialties.add(specialty);
        }
    }

    public void updateAvailability(int beds, int capacity) {
        this.availableBeds = beds;
        this.emergencyCapacity = capacity;
    }

    public boolean hasCapacity() {
        return availableBeds > 0 && emergencyCapacity > 0;
    }

    public boolean offersSpecialty(String specialty) {
        if (specialty == null) {
            return false;
        }
        for (String s : specialties) {
            if (s.equalsIgnoreCase(specialty)) {
                return true;
            }
        }
        return false;
    }
}
