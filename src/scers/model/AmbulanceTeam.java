package scers.model;

public class AmbulanceTeam extends User {
    private int crewSize;

    public AmbulanceTeam(String userId, String name, String phone, int crewSize) {
        super(userId, name, phone);
        this.crewSize = crewSize;
    }

    public int getCrewSize() {
        return crewSize;
    }

    public void setCrewSize(int crewSize) {
        this.crewSize = crewSize;
    }
}
