package com.hospital.service;

import com.hospital.model.*;
import java.util.*;
import java.util.stream.Collectors;

public class PatientService {
    private final Map<String, Patient> patients = new HashMap<>();
    private int idCounter = 1000;

    private String generatePatientId() {
        return "P" + (++idCounter);
    }

    public Patient registerPatient(String firstName, String lastName, int age, String gender,
                                   String medicalCondition, PatientCategory category) {
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new IllegalArgumentException("First name is required");
        }
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException("Last name is required");
        }
        if (age < 0 || age > 150) {
            throw new IllegalArgumentException("Age must be between 0 and 150");
        }

        String patientId = generatePatientId();
        Patient patient = new Patient(patientId, firstName.trim(), lastName.trim(), age,
                                     gender, medicalCondition, category);
        patients.put(patientId, patient);
        return patient;
    }

    public Patient searchPatient(String patientId) {
        if (patientId == null || patientId.trim().isEmpty()) {
            return null;
        }
        return patients.get(patientId.trim().toUpperCase());
    }

    public boolean updatePatient(String patientId, String firstName, String lastName,
                                 int age, String gender, String medicalCondition) {
        Patient patient = searchPatient(patientId);
        if (patient == null) {
            return false;
        }
        if (firstName != null && !firstName.trim().isEmpty()) {
            patient.setFirstName(firstName.trim());
        }
        if (lastName != null && !lastName.trim().isEmpty()) {
            patient.setLastName(lastName.trim());
        }
        if (age >= 0 && age <= 150) {
            patient.setAge(age);
        }
        if (gender != null && !gender.trim().isEmpty()) {
            patient.setGender(gender);
        }
        if (medicalCondition != null) {
            patient.setMedicalCondition(medicalCondition);
        }
        return true;
    }

    public boolean deletePatient(String patientId) {
        if (patientId == null || patientId.trim().isEmpty()) {
            return false;
        }
        return patients.remove(patientId.trim().toUpperCase()) != null;
    }

    public List<Patient> getAllPatients() {
        return new ArrayList<>(patients.values());
    }

    public List<Patient> getPatientsSortedByLastName() {
        return patients.values().stream()
                .sorted(Comparator.comparing(Patient::getLastName))
                .collect(Collectors.toList());
    }

    public List<Patient> getPatientsSortedById() {
        return patients.values().stream()
                .sorted(Comparator.comparing(Patient::getPatientId))
                .collect(Collectors.toList());
    }

    public List<Patient> getPatientsByCategory(PatientCategory category) {
        return patients.values().stream()
                .filter(p -> p.getCategory() == category)
                .collect(Collectors.toList());
    }

    public List<Inpatient> getInpatients() {
        return patients.values().stream()
                .filter(p -> p instanceof Inpatient)
                .map(p -> (Inpatient) p)
                .collect(Collectors.toList());
    }

    public Inpatient convertToInpatient(String patientId, String wardNumber, String bedNumber) {
        Patient patient = searchPatient(patientId);
        if (patient == null) {
            throw new IllegalArgumentException("Patient not found");
        }
        if (patient.getCategory() == PatientCategory.INPATIENT) {
            throw new IllegalArgumentException("Patient is already an inpatient");
        }

        Inpatient inpatient = new Inpatient(patient, wardNumber, bedNumber);
        patients.put(patientId, inpatient);
        return inpatient;
    }

    public int getTotalPatients() {
        return patients.size();
    }

    public boolean patientIdExists(String patientId) {
        return patients.containsKey(patientId);
    }

    public void displayAllPatients() {
        if (patients.isEmpty()) {
            System.out.println("\nNo patients registered.");
            return;
        }
        System.out.println("\n" + "=".repeat(100));
        System.out.println("ALL REGISTERED PATIENTS");
        System.out.println("=".repeat(100));
        for (Patient patient : patients.values()) {
            System.out.println(patient);
        }
        System.out.println("-".repeat(100));
        System.out.println("Total Patients: " + patients.size());
    }
}