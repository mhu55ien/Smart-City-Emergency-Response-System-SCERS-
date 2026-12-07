package scers.manager;

import scers.data.FileDataStore;
import scers.model.Hospital;
import scers.model.Emergency;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class HospitalManager {
    private List<Hospital> hospitals;
    private final FileDataStore dataStore;

    public HospitalManager(FileDataStore dataStore) {
        this.dataStore = dataStore;
        this.hospitals = new ArrayList<>();
    }

    public void addHospital(Hospital hospital) {
        if (hospital != null) {
            hospitals.add(hospital);
        }
    }

    public Hospital findHospital(String hospitalId) {
        for (Hospital h : hospitals) {
            if (h.getHospitalId().equalsIgnoreCase(hospitalId)) {
                return h;
            }
        }
        return null;
    }

    public List<Hospital> getAllHospitals() {
        return new ArrayList<>(hospitals);
    }

    public List<Hospital> findSuitableHospital(Emergency e) {
        List<Hospital> result = new ArrayList<>();
        for (Hospital h : hospitals) {
            if (h.hasCapacity()) {
                result.add(h);
            }
        }
        return result;
    }

    public List<Hospital> searchBySpecialty(String specialty) {
        List<Hospital> result = new ArrayList<>();
        for (Hospital h : hospitals) {
            if (h.offersSpecialty(specialty)) {
                result.add(h);
            }
        }
        return result;
    }

    public void saveAll() throws IOException {
        dataStore.saveHospitals(hospitals);
    }

    public void loadAll() throws IOException {
        List<Hospital> loaded = dataStore.loadHospitals();
        if (loaded != null) {
            hospitals = loaded;
        }
    }
}
