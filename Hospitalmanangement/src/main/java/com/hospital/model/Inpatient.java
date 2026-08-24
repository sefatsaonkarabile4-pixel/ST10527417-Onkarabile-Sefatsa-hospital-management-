package com.hospital.model;

public class Inpatient extends Patient {
    private String wardNumber;
    private String bedNumber;

    public Inpatient() {}

    public Inpatient(String patientId, String firstName, String lastName, int age,
                     String gender, String medicalCondition, String wardNumber, String bedNumber) {
        super(patientId, firstName, lastName, age, gender, medicalCondition, PatientCategory.INPATIENT);
        this.wardNumber = wardNumber;
        this.bedNumber = bedNumber;
    }

    public Inpatient(Patient patient, String wardNumber, String bedNumber) {
        super(patient.getPatientId(), patient.getFirstName(), patient.getLastName(),
              patient.getAge(), patient.getGender(), patient.getMedicalCondition(),
              PatientCategory.INPATIENT);
        this.wardNumber = wardNumber;
        this.bedNumber = bedNumber;
    }

    public String getWardNumber() { return wardNumber; }
    public void setWardNumber(String wardNumber) { this.wardNumber = wardNumber; }
    public String getBedNumber() { return bedNumber; }
    public void setBedNumber(String bedNumber) { this.bedNumber = bedNumber; }

    @Override
    public String displayDetails() {
        return String.format("Patient ID: %s | Name: %s %s | Age: %d | Gender: %s | Condition: %s | Category: %s | Ward: %s | Bed: %s",
                getPatientId(), getFirstName(), getLastName(), getAge(), getGender(),
                getMedicalCondition(), getCategory().getDisplayName(), wardNumber, bedNumber);
    }

    @Override
    public String toString() {
        return displayDetails();
    }
}