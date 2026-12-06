package scers.manager;

import scers.data.FileDataStore;
import scers.model.Ambulance;
import scers.model.AmbulanceTeam;
import scers.model.Emergency;
import scers.model.EmergencyOperator;
import scers.model.EmergencyStatus;
import scers.model.User;
import scers.model.Witness;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class EmergencyManager {
    private List<Emergency> emergencies;
    private List<Ambulance> ambulances;
    private List<User> users;
    private final FileDataStore dataStore;
    private final AtomicInteger idCounter;

    public EmergencyManager(FileDataStore dataStore) {
        this.dataStore = dataStore;
        this.emergencies = new ArrayList<>();
        this.ambulances = new ArrayList<>();
        this.users = new ArrayList<>();
        this.idCounter = new AtomicInteger(1000);
    }

    public String generateIncidentId() {
        return "INC-" + idCounter.getAndIncrement();
    }

    public Emergency createEmergency(String location, String description, int numberOfPatients) {
        String id = generateIncidentId();
        Emergency e = new Emergency(id, location, description, numberOfPatients);
        emergencies.add(e);
        return e;
    }

    public void addEmergency(Emergency e) {
        if (e != null && !emergencies.contains(e)) {
            emergencies.add(e);
        }
    }

    public void registerEmergency(Emergency emergency) {
        if (emergency != null) {
            emergencies.add(emergency);
        }
    }

    public Emergency findEmergency(String incidentId) {
        if (incidentId == null) {
            return null;
        }
        for (Emergency e : emergencies) {
            if (e.getIncidentId().equalsIgnoreCase(incidentId.trim())) {
                return e;
            }
        }
        return null;
    }

    public Emergency searchEmergencyInFile(String incidentId) throws IOException {
        return dataStore.searchEmergencyInFile(incidentId);
    }

    public List<Emergency> getAllEmergencies() {
        return new ArrayList<>(emergencies);
    }

    public List<Emergency> getEmergenciesByStatus(EmergencyStatus status) {
        List<Emergency> result = new ArrayList<>();
        for (Emergency e : emergencies) {
            if (e.getStatus() == status) {
                result.add(e);
            }
        }
        return result;
    }

    public void updateStatus(String incidentId, EmergencyStatus status) {
        Emergency e = findEmergency(incidentId);
        if (e != null && status != null) {
            e.updateStatus(status);
        }
    }

    public void addAmbulance(Ambulance ambulance) {
        if (ambulance != null && !ambulances.contains(ambulance)) {
            ambulances.add(ambulance);
        }
    }

    public List<Ambulance> getAvailableAmbulances() {
        List<Ambulance> result = new ArrayList<>();
        for (Ambulance a : ambulances) {
            if (a.isAvailable()) {
                result.add(a);
            }
        }
        return result;
    }

    public List<Ambulance> getAllAmbulances() {
        return new ArrayList<>(ambulances);
    }

    public void addUser(User user) {
        if (user != null && !users.contains(user)) {
            users.add(user);
        }
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(users);
    }

    public List<Witness> getWitnesses() {
        List<Witness> result = new ArrayList<>();
        for (User u : users) {
            if (u instanceof Witness w) {
                result.add(w);
            }
        }
        return result;
    }

    public List<EmergencyOperator> getOperators() {
        List<EmergencyOperator> result = new ArrayList<>();
        for (User u : users) {
            if (u instanceof EmergencyOperator op) {
                result.add(op);
            }
        }
        return result;
    }

    public List<AmbulanceTeam> getAmbulanceTeams() {
        List<AmbulanceTeam> result = new ArrayList<>();
        for (User u : users) {
            if (u instanceof AmbulanceTeam team) {
                result.add(team);
            }
        }
        return result;
    }

    public void saveAll() throws IOException {
        dataStore.saveUsers(users);
        dataStore.saveAmbulances(ambulances);
        dataStore.saveEmergencies(emergencies);
    }

    public void loadAll() throws IOException {
        List<User> loadedUsers = dataStore.loadUsers();
        if (loadedUsers != null) {
            users = loadedUsers;
        }
        List<Ambulance> loadedAmb = dataStore.loadAmbulances();
        if (loadedAmb != null) {
            ambulances = loadedAmb;
        }
        List<Emergency> loaded = dataStore.loadEmergencies();
        if (loaded != null) {
            emergencies = loaded;
        }
        // Keep ambulance references in sync with loaded emergency assignments
        for (Emergency e : emergencies) {
            for (int i = 0; i < e.getAssignedAmbulances().size(); i++) {
                Ambulance assigned = e.getAssignedAmbulances().get(i);
                for (Ambulance master : ambulances) {
                    if (master.getAmbulanceId().equals(assigned.getAmbulanceId())) {
                        e.replaceAssignedAmbulance(i, master);
                        if (!master.isAvailable() && e.getStatus() != EmergencyStatus.CLOSED) {
                            master.setCurrentEmergency(e);
                        }
                        break;
                    }
                }
            }
            if (e.getHospitalTransfer() != null && e.getHospitalTransfer().getEmergency() == null) {
                e.getHospitalTransfer().setEmergency(e);
            }
        }
        // Pair ambulance teams with ambulances by order if unset
        List<AmbulanceTeam> teams = getAmbulanceTeams();
        for (int i = 0; i < teams.size() && i < ambulances.size(); i++) {
            if (teams.get(i).getAmbulance() == null) {
                teams.get(i).setAmbulance(ambulances.get(i));
            }
        }
        // Sync id counter to avoid collisions
        for (Emergency e : emergencies) {
            String id = e.getIncidentId();
            if (id != null && id.startsWith("INC-")) {
                try {
                    int num = Integer.parseInt(id.substring(4));
                    if (num >= idCounter.get()) {
                        idCounter.set(num + 1);
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
    }
}
