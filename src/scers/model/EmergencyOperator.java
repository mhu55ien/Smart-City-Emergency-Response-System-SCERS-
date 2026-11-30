package scers.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EmergencyOperator extends User {
    private static final long serialVersionUID = 1L;

    private List<Emergency> verifiedEmergencies;

    public EmergencyOperator(String userId, String name, String phone) {
        super(userId, name, phone);
        this.verifiedEmergencies = new ArrayList<>();
    }

    public List<Emergency> getVerifiedEmergencies() {
        return Collections.unmodifiableList(verifiedEmergencies);
    }

    public void addVerifiedEmergency(Emergency emergency) {
        if (emergency != null && !verifiedEmergencies.contains(emergency)) {
            verifiedEmergencies.add(emergency);
        }
    }

    public void replaceVerifiedEmergency(int index, Emergency emergency) {
        if (index >= 0 && index < verifiedEmergencies.size() && emergency != null) {
            verifiedEmergencies.set(index, emergency);
        }
    }

    public void verifyEmergency(Emergency e, String type, String severity) {
        if (e == null) {
            throw new IllegalArgumentException("Emergency cannot be null.");
        }
        e.classify(type, severity);
        e.verify();
        e.setVerifiedBy(this);
        addVerifiedEmergency(e);
    }

    public void assignAmbulance(Emergency e, Ambulance a) {
        if (e == null || a == null) {
            throw new IllegalArgumentException("Emergency and Ambulance cannot be null.");
        }
        if (!a.isAvailable()) {
            throw new IllegalStateException("Ambulance " + a.getAmbulanceId() + " is not available.");
        }
        a.setAvailable(false);
        a.setCurrentEmergency(e);
        e.addAmbulance(a);
        if (e.getStatus() == EmergencyStatus.VERIFIED || e.getStatus() == EmergencyStatus.REPORTED) {
            e.updateStatus(EmergencyStatus.RESPONDING);
        }
    }
}
