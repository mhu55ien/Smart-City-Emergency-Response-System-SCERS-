package scers.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Witness extends User {
    private static final long serialVersionUID = 1L;

    private int reportsSubmitted;
    private List<Emergency> reportedEmergencies;

    public Witness(String userId, String name, String phone) {
        super(userId, name, phone);
        this.reportsSubmitted = 0;
        this.reportedEmergencies = new ArrayList<>();
    }

    public int getReportsSubmitted() {
        return reportsSubmitted;
    }

    public void incrementReportsSubmitted() {
        this.reportsSubmitted++;
    }

    public List<Emergency> getReportedEmergencies() {
        return Collections.unmodifiableList(reportedEmergencies);
    }

    public void addReportedEmergency(Emergency emergency) {
        if (emergency != null && !reportedEmergencies.contains(emergency)) {
            reportedEmergencies.add(emergency);
        }
    }

    public void replaceReportedEmergency(int index, Emergency emergency) {
        if (index >= 0 && index < reportedEmergencies.size() && emergency != null) {
            reportedEmergencies.set(index, emergency);
        }
    }

    public Emergency reportEmergency(String location, String description, int numberOfPatients) {
        String tempId = "INC-" + System.currentTimeMillis();
        return reportEmergency(tempId, location, description, numberOfPatients);
    }

    public Emergency reportEmergency(String incidentId, String location, String description, int numberOfPatients) {
        Emergency emergency = new Emergency(incidentId, location, description, numberOfPatients);
        emergency.setReportedBy(this);
        this.reportedEmergencies.add(emergency);
        incrementReportsSubmitted();
        return emergency;
    }
}
