package com.hospital.service;

import com.hospital.model.Patient;
import com.hospital.model.PatientCategory;
import java.util.List;

public class ReportService {
    private final PatientService patientService;
    private final BedService bedService;

    public ReportService(PatientService patientService, BedService bedService) {
        this.patientService = patientService;
        this.bedService = bedService;
    }

    public void displayAllPatients() {
        patientService.displayAllPatients();
    }

    public void displayAvailableBeds() {
        bedService.displayAvailableBeds();
    }

    public void displayOccupiedBeds() {
        bedService.displayOccupiedBeds();
    }

    public void displayTotalPatients() {
        System.out.println("\n" + "=".repeat(40));
        System.out.println("TOTAL REGISTERED PATIENTS");
        System.out.println("=".repeat(40));
        System.out.println("Total Patients: " + patientService.getTotalPatients());
        System.out.println("\nBreakdown by Category:");
        for (PatientCategory category : PatientCategory.values()) {
            List<Patient> patients = patientService.getPatientsByCategory(category);
            System.out.println("  " + category.getDisplayName() + ": " + patients.size());
        }
    }

    public void displayOccupiedBedCount() {
        System.out.println("\n" + "=".repeat(40));
        System.out.println("OCCUPIED BEDS");
        System.out.println("=".repeat(40));
        System.out.println("Occupied Beds: " + bedService.getOccupiedBedCount() + " / " + BedService.TOTAL_BEDS);
        System.out.println("Available Beds: " + bedService.getAvailableBedCount() + " / " + BedService.TOTAL_BEDS);
    }

    public void displayOccupancyPercentage() {
        System.out.println("\n" + "=".repeat(40));
        System.out.println("WARD OCCUPANCY");
        System.out.println("=".repeat(40));
        System.out.printf("Occupancy Rate: %.1f%%%n", bedService.getOccupancyPercentage());
        System.out.println("Occupied: " + bedService.getOccupiedBedCount());
        System.out.println("Available: " + bedService.getAvailableBedCount());
        System.out.println("Total Beds: " + BedService.TOTAL_BEDS);
    }

    public void generateWardReport() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("WARD REPORT - " + java.time.LocalDate.now());
        System.out.println("=".repeat(60));
        displayTotalPatients();
        System.out.println();
        displayOccupiedBedCount();
        System.out.println();
        displayOccupancyPercentage();
        System.out.println();
        bedService.displayWardLayout();
    }

    public void displayPatientsSortedByLastName() {
        List<Patient> patients = patientService.getPatientsSortedByLastName();
        System.out.println("\n" + "=".repeat(60));
        System.out.println("PATIENTS SORTED BY LAST NAME");
        System.out.println("=".repeat(60));
        for (Patient p : patients) {
            System.out.println(p);
        }
        System.out.println("Total: " + patients.size());
    }

    public void displayPatientsSortedById() {
        List<Patient> patients = patientService.getPatientsSortedById();
        System.out.println("\n" + "=".repeat(60));
        System.out.println("PATIENTS SORTED BY PATIENT ID");
        System.out.println("=".repeat(60));
        for (Patient p : patients) {
            System.out.println(p);
        }
        System.out.println("Total: " + patients.size());
    }
}