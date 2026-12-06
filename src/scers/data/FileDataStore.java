package scers.data;

import scers.model.Ambulance;
import scers.model.AmbulanceTeam;
import scers.model.AssistanceRecord;
import scers.model.Emergency;
import scers.model.EmergencyOperator;
import scers.model.EmergencyStatus;
import scers.model.Hospital;
import scers.model.HospitalTransfer;
import scers.model.Patient;
import scers.model.User;
import scers.model.Witness;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Handles file persistence (read, write, search) for all SCERS entities.
 * Stores data across four files in the configured directory:
 * users.dat, emergencies.dat, ambulances.dat, and hospitals.dat.
 */
public class FileDataStore {
    private static final String DELIM = "|";
    private static final String SUB_DELIM = ",";
    private static final String RECORD_DELIM = ";";

    private final String filePath;

    public FileDataStore(String filePath) {
        this.filePath = filePath;
        File dir = new File(filePath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public String getFilePath() {
        return filePath;
    }

    private File resolveFile(String fileName) {
        return new File(filePath, fileName);
    }

    private String sanitize(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("|", "/").replace(";", ",").replace("~", "-").replace("\n", " ").replace("\r", "");
    }

    public void saveEmergencies(List<Emergency> emergencies) throws IOException {
        File file = resolveFile("emergencies.dat");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (Emergency e : emergencies) {
                StringBuilder ambIds = new StringBuilder();
                for (Ambulance a : e.getAssignedAmbulances()) {
                    if (ambIds.length() > 0) ambIds.append(SUB_DELIM);
                    ambIds.append(sanitize(a.getAmbulanceId()));
                }

                StringBuilder recordsStr = new StringBuilder();
                for (AssistanceRecord r : e.getAssistanceRecords()) {
                    if (recordsStr.length() > 0) recordsStr.append(RECORD_DELIM);
                    recordsStr.append(sanitize(r.getRecordId())).append("~")
                              .append(sanitize(r.getDescription())).append("~")
                              .append(r.getRecordedAt().toString());
                }

                StringBuilder patientsStr = new StringBuilder();
                for (Patient p : e.getPatients()) {
                    if (patientsStr.length() > 0) patientsStr.append(RECORD_DELIM);
                    patientsStr.append(sanitize(p.getPatientId())).append("~")
                               .append(sanitize(p.getName())).append("~")
                               .append(p.getAge()).append("~")
                               .append(sanitize(p.getCondition()));
                }

                String transferStr = "";
                if (e.getHospitalTransfer() != null) {
                    HospitalTransfer t = e.getHospitalTransfer();
                    String hospId = (t.getHospital() != null) ? sanitize(t.getHospital().getHospitalId()) : "";
                    String timeStr = (t.getTransferTime() != null) ? t.getTransferTime().toString() : "";
                    transferStr = sanitize(t.getTransferId()) + "~" + timeStr + "~" + hospId;
                }

                String line = String.join(DELIM,
                        sanitize(e.getIncidentId()),
                        sanitize(e.getLocation()),
                        e.getDateTime().toString(),
                        sanitize(e.getType()),
                        sanitize(e.getSeverity()),
                        String.valueOf(e.getNumberOfPatients()),
                        sanitize(e.getDescription()),
                        e.getStatus().name(),
                        ambIds.toString(),
                        patientsStr.toString(),
                        recordsStr.toString(),
                        transferStr);
                writer.write(line);
                writer.newLine();
            }
        }
    }

    public List<Emergency> loadEmergencies() throws IOException {
        List<Emergency> list = new ArrayList<>();
        File file = resolveFile("emergencies.dat");
        if (!file.exists()) {
            return list;
        }

        List<Ambulance> allAmbulances = loadAmbulances();
        List<Hospital> allHospitals = loadHospitals();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.split("\\|", -1);
                if (parts.length < 8) continue;

                Emergency e = new Emergency(
                        parts[0],
                        parts[1],
                        LocalDateTime.parse(parts[2]),
                        parts[3],
                        parts[4],
                        Integer.parseInt(parts[5]),
                        parts[6],
                        EmergencyStatus.valueOf(parts[7])
                );

                if (parts.length > 8 && !parts[8].isBlank()) {
                    for (String ambId : parts[8].split(SUB_DELIM)) {
                        for (Ambulance a : allAmbulances) {
                            if (a.getAmbulanceId().equals(ambId)) {
                                e.addAmbulance(a);
                                break;
                            }
                        }
                    }
                }

                if (parts.length > 9 && !parts[9].isBlank()) {
                    for (String pEntry : parts[9].split(RECORD_DELIM)) {
                        String[] pFields = pEntry.split("~", -1);
                        if (pFields.length >= 4) {
                            e.addPatient(new Patient(pFields[0], pFields[1], Integer.parseInt(pFields[2]), pFields[3]));
                        }
                    }
                }

                if (parts.length > 10 && !parts[10].isBlank()) {
                    for (String rEntry : parts[10].split(RECORD_DELIM)) {
                        String[] rFields = rEntry.split("~", -1);
                        if (rFields.length >= 3) {
                            e.addAssistanceRecord(new AssistanceRecord(rFields[0], rFields[1], LocalDateTime.parse(rFields[2])));
                        }
                    }
                }

                if (parts.length > 11 && !parts[11].isBlank()) {
                    String[] tFields = parts[11].split("~", -1);
                    if (tFields.length >= 1 && !tFields[0].isBlank()) {
                        LocalDateTime tTime = (tFields.length >= 2 && !tFields[1].isBlank())
                                ? LocalDateTime.parse(tFields[1]) : null;
                        Hospital targetHosp = null;
                        if (tFields.length >= 3 && !tFields[2].isBlank()) {
                            for (Hospital h : allHospitals) {
                                if (h.getHospitalId().equals(tFields[2])) {
                                    targetHosp = h;
                                    break;
                                }
                            }
                        }
                        e.setHospitalTransfer(new HospitalTransfer(tFields[0], tTime, targetHosp));
                    }
                }

                list.add(e);
            }
        }
        return list;
    }

    public void saveHospitals(List<Hospital> hospitals) throws IOException {
        File file = resolveFile("hospitals.dat");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (Hospital h : hospitals) {
                String specs = String.join(SUB_DELIM, h.getSpecialties());
                String line = String.join(DELIM,
                        sanitize(h.getHospitalId()),
                        sanitize(h.getName()),
                        sanitize(h.getLocation()),
                        String.valueOf(h.getAvailableBeds()),
                        String.valueOf(h.getEmergencyCapacity()),
                        specs);
                writer.write(line);
                writer.newLine();
            }
        }
    }

    public List<Hospital> loadHospitals() throws IOException {
        List<Hospital> list = new ArrayList<>();
        File file = resolveFile("hospitals.dat");
        if (!file.exists()) {
            return list;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.split("\\|", -1);
                if (parts.length < 6) continue;

                List<String> specs = parts[5].isBlank()
                        ? new ArrayList<>()
                        : Arrays.asList(parts[5].split(SUB_DELIM));
                list.add(new Hospital(
                        parts[0],
                        parts[1],
                        parts[2],
                        Integer.parseInt(parts[3]),
                        Integer.parseInt(parts[4]),
                        specs));
            }
        }
        return list;
    }

    public void saveAmbulances(List<Ambulance> ambulances) throws IOException {
        File file = resolveFile("ambulances.dat");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (Ambulance a : ambulances) {
                String line = String.join(DELIM,
                        sanitize(a.getAmbulanceId()),
                        sanitize(a.getRegistrationNumber()),
                        String.valueOf(a.isAvailable()));
                writer.write(line);
                writer.newLine();
            }
        }
    }

    public List<Ambulance> loadAmbulances() throws IOException {
        List<Ambulance> list = new ArrayList<>();
        File file = resolveFile("ambulances.dat");
        if (!file.exists()) {
            return list;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.split("\\|", -1);
                if (parts.length < 3) continue;
                list.add(new Ambulance(parts[0], parts[1], Boolean.parseBoolean(parts[2])));
            }
        }
        return list;
    }

    public void saveUsers(List<User> users) throws IOException {
        File file = resolveFile("users.dat");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (User u : users) {
                String role;
                String extra = "";
                if (u instanceof Witness w) {
                    role = "WITNESS";
                    extra = String.valueOf(w.getReportsSubmitted());
                } else if (u instanceof EmergencyOperator) {
                    role = "OPERATOR";
                } else if (u instanceof AmbulanceTeam t) {
                    role = "AMBULANCE_TEAM";
                    extra = String.valueOf(t.getCrewSize());
                } else {
                    role = "USER";
                }

                String line = String.join(DELIM,
                        role,
                        sanitize(u.getUserId()),
                        sanitize(u.getName()),
                        sanitize(u.getPhone()),
                        extra);
                writer.write(line);
                writer.newLine();
            }
        }
    }

    public List<User> loadUsers() throws IOException {
        List<User> list = new ArrayList<>();
        File file = resolveFile("users.dat");
        if (!file.exists()) {
            return list;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.split("\\|", -1);
                if (parts.length < 4) continue;

                switch (parts[0]) {
                    case "WITNESS" -> list.add(new Witness(parts[1], parts[2], parts[3]));
                    case "OPERATOR" -> list.add(new EmergencyOperator(parts[1], parts[2], parts[3]));
                    case "AMBULANCE_TEAM" -> {
                        int crewSize = (parts.length >= 5 && !parts[4].isBlank()) ? Integer.parseInt(parts[4]) : 2;
                        list.add(new AmbulanceTeam(parts[1], parts[2], parts[3], crewSize));
                    }
                    default -> {}
                }
            }
        }
        return list;
    }

    public Emergency searchEmergencyInFile(String incidentId) throws IOException {
        for (Emergency e : loadEmergencies()) {
            if (e.getIncidentId().equalsIgnoreCase(incidentId)) {
                return e;
            }
        }
        return null;
    }

    public List<Hospital> searchHospitalsBySpecialtyInFile(String specialty) throws IOException {
        List<Hospital> matches = new ArrayList<>();
        for (Hospital h : loadHospitals()) {
            if (h.offersSpecialty(specialty)) {
                matches.add(h);
            }
        }
        return matches;
    }
}
