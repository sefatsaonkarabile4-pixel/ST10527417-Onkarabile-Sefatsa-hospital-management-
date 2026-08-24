package com.hospital;

import com.hospital.model.*;
import com.hospital.service.*;
import com.hospital.util.*;
import java.util.List;

public class HospitalSystem {
    private static final PatientService patientService = new PatientService();
    private static final BedService bedService = new BedService();
    private static final ReportService reportService = new ReportService(patientService, bedService);

    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println(" MEDICARE HOSPITAL - PATIENT ADMISSION SYSTEM");
        System.out.println("=".repeat(60));
        System.out.println(" Student Name: [Onkarabile Sefatsa]");
        System.out.println(" Date: " + java.time.LocalDate.now());
        System.out.println("=".repeat(60));

        boolean running = true;
        while (running) {
            displayMainMenu();
            int choice = MenuUtil.getIntInput("Enter your choice (0-7): ", 0, 7);

            switch (choice) {
                case 1 -> managePatients();
                case 2 -> manageBeds();
                case 3 -> generateReports();
                case 4 -> registerPatient();
                case 5 -> patientService.displayAllPatients();
                case 6 -> bedService.displayWardLayout();
                case 7 -> viewStatistics();
                case 0 -> {
                    System.out.println("\nThank you for using MediCare Hospital System!");
                    running = false;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private static void displayMainMenu() {
        System.out.println("n" + "=".repeat(60));
        System.out.println("MAIN MENU");
        System.out.println("=".repeat(60));
        System.out.println("1. Patient Management");
        System.out.println("2. Bed Management");
        System.out.println("3. Reports");
        System.out.println("4. Register New Patient");
        System.out.println("5. View All Patients");
        System.out.println("6. View Ward Layout");
        System.out.println("7. View Statistics");
        System.out.println("0. Exit");
        System.out.println("=".repeat(60));
    }

    private static void managePatients() {
        boolean back = false;
        while (!back) {
            System.out.println("n" + "=".repeat(50));
            System.out.println("PATIENT MANAGEMENT");
            System.out.println("=".repeat(50));
            System.out.println("1. Register New Patient");
            System.out.println("2. Search Patient by ID");
            System.out.println("3. Update Patient Details");
            System.out.println("4. Delete Patient");
            System.out.println("5. View All Patients");
            System.out.println("6. View Patients by Category");
            System.out.println("7. Convert to Inpatient");
            System.out.println("0. Back");
            System.out.println("=".repeat(50));

            int choice = MenuUtil.getIntInput("Enter your choice: ", 0, 7);

            switch (choice) {
                case 1 -> registerPatient();
                case 2 -> searchPatient();
                case 3 -> updatePatient();
                case 4 -> deletePatient();
                case 5 -> patientService.displayAllPatients();
                case 6 -> viewPatientsByCategory();
                case 7 -> convertToInpatient();
                case 0 -> back = true;
            }
            if (choice != 0) {
                MenuUtil.pressEnterToContinue();
            }
        }
    }

    private static void registerPatient() {
        System.out.println("\n" + "=".repeat(40));
        System.out.println("REGISTER NEW PATIENT");
        System.out.println("=".repeat(40));

        String firstName = MenuUtil.getStringInput("First Name: ", true);
        String lastName = MenuUtil.getStringInput("Last Name: ", true);
        int age = MenuUtil.getPositiveInt("Age: ");
        String gender = MenuUtil.getGenderInput("Gender (Male/Female/Other): ");
        String condition = MenuUtil.getStringInput("Medical Condition: ");

        System.out.println("\nPatient Categories:");
        System.out.println("1. Inpatient");
        System.out.println("2. Outpatient");
        System.out.println("3. Emergency");
        int categoryChoice = MenuUtil.getIntInput("Select category: ", 1, 3);

        PatientCategory category;
        String bedId = null;

        if (categoryChoice == 1) {
            category = PatientCategory.INPATIENT;
            if (!bedService.hasAvailableBeds()) {
                System.out.println("No beds available. Registering as outpatient.");
                category = PatientCategory.OUTPATIENT;
            } else {
                bedService.displayAvailableBeds();
                bedId = MenuUtil.getStringInput("Enter Bed ID (B01-B20): ", true);
                if (!bedService.isBedAvailable(bedId)) {
                    System.out.println("Bed not available. Registering as outpatient.");
                    category = PatientCategory.OUTPATIENT;
                    bedId = null;
                }
            }
        } else {
            category = categoryChoice == 2 ? PatientCategory.OUTPATIENT : PatientCategory.EMERGENCY;
        }

        try {
            Patient patient = patientService.registerPatient(firstName, lastName, age, gender, condition, category);
            
            if (category == PatientCategory.INPATIENT && bedId != null) {
                patientService.convertToInpatient(patient.getPatientId(), "Ward-1", bedId);
                bedService.allocateBed(bedId, patient.getPatientId());
                System.out.println("\n Bed " + bedId + " allocated!");
            }

            System.out.println("\n Patient registered successfully!");
            System.out.println("Patient ID: " + patient.getPatientId());
        } catch (IllegalArgumentException e) {
            System.out.println("\n Registration failed: " + e.getMessage());
        }
    }

    private static void searchPatient() {
        String patientId = MenuUtil.getStringInput("Enter Patient ID: ", true);
        Patient patient = patientService.searchPatient(patientId);
        
        if (patient == null) {
            System.out.println("\n Patient not found.");
        } else {
            System.out.println("\n" + "=".repeat(50));
            System.out.println("PATIENT FOUND");
            System.out.println("=".repeat(50));
            System.out.println(patient.displayDetails());
        }
    }

    private static void updatePatient() {
        String patientId = MenuUtil.getStringInput("Enter Patient ID: ", true);
        Patient patient = patientService.searchPatient(patientId);
        
        if (patient == null) {
            System.out.println("\n Patient not found.");
            return;
        }

        System.out.println("\nCurrent details:");
        System.out.println(patient.displayDetails());
        System.out.println("\nLeave blank to keep current value.");

        String firstName = MenuUtil.getStringInput("First Name (" + patient.getFirstName() + "): ");
        String lastName = MenuUtil.getStringInput("Last Name (" + patient.getLastName() + "): ");
        int age = patient.getAge();
        String ageInput = MenuUtil.getStringInput("Age (" + age + "): ");
        if (!ageInput.isEmpty()) {
            try { age = Integer.parseInt(ageInput); } catch (Exception e) {}
        }
        String gender = MenuUtil.getStringInput("Gender (" + patient.getGender() + "): ");
        String condition = MenuUtil.getStringInput("Medical Condition (" + patient.getMedicalCondition() + "): ");

        boolean updated = patientService.updatePatient(
                patientId,
                firstName.isEmpty() ? null : firstName,
                lastName.isEmpty() ? null : lastName,
                age,
                gender.isEmpty() ? null : gender,
                condition.isEmpty() ? null : condition
        );

        System.out.println(updated ? "\n Patient updated!" : "\n Update failed.");
    }

    private static void deletePatient() {
        String patientId = MenuUtil.getStringInput("Enter Patient ID: ", true);
        Patient patient = patientService.searchPatient(patientId);
        
        if (patient == null) {
            System.out.println("\n Patient not found.");
            return;
        }

        System.out.println("\n" + patient.displayDetails());
        String confirm = MenuUtil.getStringInput("Delete this patient? (y/n): ");
        
        if (confirm.equalsIgnoreCase("y")) {
            if (patient instanceof Inpatient) {
                bedService.releaseBedByPatientId(patientId);
            }
            if (patientService.deletePatient(patientId)) {
                System.out.println("\n Patient deleted!");
            }
        }
    }

    private static void viewPatientsByCategory() {
        System.out.println("\n1. Inpatients");
        System.out.println("2. Outpatients");
        System.out.println("3. Emergency");
        int choice = MenuUtil.getIntInput("Select: ", 1, 3);
        
        PatientCategory category = switch (choice) {
            case 1 -> PatientCategory.INPATIENT;
            case 2 -> PatientCategory.OUTPATIENT;
            default -> PatientCategory.EMERGENCY;
        };
        
        List<Patient> patients = patientService.getPatientsByCategory(category);
        System.out.println("\n" + category.getDisplayName() + "S (" + patients.size() + ")");
        patients.forEach(System.out::println);
    }

    private static void convertToInpatient() {
        String patientId = MenuUtil.getStringInput("Enter Patient ID: ", true);
        Patient patient = patientService.searchPatient(patientId);
        
        if (patient == null || patient.getCategory() == PatientCategory.INPATIENT) {
            System.out.println("\n Cannot convert.");
            return;
        }
        
        if (!bedService.hasAvailableBeds()) {
            System.out.println("\n No beds available.");
            return;
        }
        
        bedService.displayAvailableBeds();
        String bedId = MenuUtil.getStringInput("Enter Bed ID: ", true);
        
        if (!bedService.isBedAvailable(bedId)) {
            System.out.println("\n Bed not available.");
            return;
        }
        
        try {
            patientService.convertToInpatient(patientId, "Ward-1", bedId);
            bedService.allocateBed(bedId, patientId);
            System.out.println("\n Converted to inpatient!");
        } catch (Exception e) {
            System.out.println("\n Conversion failed: " + e.getMessage());
        }
    }

    private static void manageBeds() {
        boolean back = false;
        while (!back) {
            System.out.println("\n" + "=".repeat(50));
            System.out.println("BED MANAGEMENT");
            System.out.println("=".repeat(50));
            System.out.println("1. Allocate Bed");
            System.out.println("2. Release Bed");
            System.out.println("3. View Ward Layout");
            System.out.println("4. View Available Beds");
            System.out.println("5. View Occupied Beds");
            System.out.println("0. Back");
            System.out.println("=".repeat(50));

            int choice = MenuUtil.getIntInput("Enter your choice: ", 0, 5);

            switch (choice) {
                case 1 -> allocateBed();
                case 2 -> releaseBed();
                case 3 -> bedService.displayWardLayout();
                case 4 -> bedService.displayAvailableBeds();
                case 5 -> bedService.displayOccupiedBeds();
                case 0 -> back = true;
            }
            if (choice != 0) {
                MenuUtil.pressEnterToContinue();
            }
        }
    }

    private static void allocateBed() {
        if (!bedService.hasAvailableBeds()) {
            System.out.println("\n No beds available.");
            return;
        }
        
        String patientId = MenuUtil.getStringInput("Enter Patient ID: ", true);
        Patient patient = patientService.searchPatient(patientId);
        
        if (patient == null || patient.getCategory() != PatientCategory.INPATIENT) {
            System.out.println("\n Patient not found or not inpatient.");
            return;
        }
        
        bedService.displayAvailableBeds();
        String bedId = MenuUtil.getStringInput("Enter Bed ID: ", true);
        
        if (bedService.allocateBed(bedId, patientId)) {
            System.out.println("\n Bed allocated!");
        } else {
            System.out.println("\n Allocation failed.");
        }
    }

    private static void releaseBed() {
        if (bedService.getOccupiedBedCount() == 0) {
            System.out.println("\nNo beds occupied.");
            return;
        }
        
        bedService.displayOccupiedBeds();
        String bedId = MenuUtil.getStringInput("Enter Bed ID: ", true);
        
        if (bedService.releaseBed(bedId)) {
            System.out.println("\n Bed released!");
        } else {
            System.out.println("\n Release failed.");
        }
    }

    private static void generateReports() {
        boolean back = false;
        while (!back) {
            System.out.println("\n" + "=".repeat(50));
            System.out.println("REPORTS");
            System.out.println("=".repeat(50));
            System.out.println("1. All Patients");
            System.out.println("2. Available Beds");
            System.out.println("3. Occupied Beds");
            System.out.println("4. Total Patients");
            System.out.println("5. Occupied Beds Count");
            System.out.println("6. Occupancy Percentage");
            System.out.println("7. Sorted by Last Name");
            System.out.println("8. Sorted by ID");
            System.out.println("9. Comprehensive Report");
            System.out.println("0. Back");
            System.out.println("=".repeat(50));

            int choice = MenuUtil.getIntInput("Enter your choice: ", 0, 9);

            switch (choice) {
                case 1 -> reportService.displayAllPatients();
                case 2 -> reportService.displayAvailableBeds();
                case 3 -> reportService.displayOccupiedBeds();
                case 4 -> reportService.displayTotalPatients();
                case 5 -> reportService.displayOccupiedBedCount();
                case 6 -> reportService.displayOccupancyPercentage();
                case 7 -> reportService.displayPatientsSortedByLastName();
                case 8 -> reportService.displayPatientsSortedById();
                case 9 -> reportService.generateWardReport();
                case 0 -> back = true;
            }
            if (choice != 0) {
                MenuUtil.pressEnterToContinue();
            }
        }
    }

    private static void viewStatistics() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("HOSPITAL STATISTICS");
        System.out.println("=".repeat(50));
        
        System.out.println("\nPATIENTS:");
        System.out.println("Total: " + patientService.getTotalPatients());
        for (PatientCategory category : PatientCategory.values()) {
            System.out.println("  " + category.getDisplayName() + ": " + 
                patientService.getPatientsByCategory(category).size());
        }
        
        System.out.println("\nBEDS:");
        System.out.println("Total: " + BedService.TOTAL_BEDS);
        System.out.println("Occupied: " + bedService.getOccupiedBedCount());
        System.out.println("Available: " + bedService.getAvailableBedCount());
        System.out.printf("Occupancy: %.1f%%%n", bedService.getOccupancyPercentage());
        
        MenuUtil.pressEnterToContinue();
    }
}
