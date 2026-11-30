package scers.model;

import java.io.Serializable;

public class Patient implements Serializable {
    private static final long serialVersionUID = 1L;

    private String patientId;
    private String name;
    private int age;
    private String condition;

    public Patient(String patientId, String name, int age, String condition) {
        this.patientId = patientId;
        this.name = name;
        this.age = age;
        this.condition = condition;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    @Override
    public String toString() {
        return patientId + ": " + name + " (" + age + "y) - " + condition;
    }
}
