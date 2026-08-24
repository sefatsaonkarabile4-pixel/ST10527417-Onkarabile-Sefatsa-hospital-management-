package com.hospital.service;

import com.hospital.model.Bed;
import java.util.*;

public class BedService {
    public static final int ROWS = 4;
    public static final int COLS = 5;
    public static final int TOTAL_BEDS = ROWS * COLS;

    private final Map<String, Bed> beds = new LinkedHashMap<>();

    public BedService() {
        initializeBeds();
    }

    private void initializeBeds() {
        for (int row = 1; row <= ROWS; row++) {
            for (int col = 1; col <= COLS; col++) {
                int bedNumber = (row - 1) * COLS + col;
                String bedId = String.format("B%02d", bedNumber);
                beds.put(bedId, new Bed(bedId));
            }
        }
    }

    public boolean allocateBed(String bedId, String patientId) {
        if (bedId == null || patientId == null) {
            return false;
        }
        Bed bed = beds.get(bedId.toUpperCase());
        if (bed == null || bed.isOccupied()) {
            return false;
        }
        bed.occupy(patientId);
        return true;
    }

    public boolean releaseBed(String bedId) {
        if (bedId == null) {
            return false;
        }
        Bed bed = beds.get(bedId.toUpperCase());
        if (bed == null || !bed.isOccupied()) {
            return false;
        }
        bed.release();
        return true;
    }

    public boolean releaseBedByPatientId(String patientId) {
        if (patientId == null) {
            return false;
        }
        for (Bed bed : beds.values()) {
            if (patientId.equals(bed.getPatientId())) {
                bed.release();
                return true;
            }
        }
        return false;
    }

    public boolean isBedAvailable(String bedId) {
        Bed bed = beds.get(bedId);
        return bed != null && !bed.isOccupied();
    }

    public List<Bed> getAvailableBeds() {
        List<Bed> available = new ArrayList<>();
        for (Bed bed : beds.values()) {
            if (!bed.isOccupied()) {
                available.add(bed);
            }
        }
        return available;
    }

    public List<Bed> getOccupiedBeds() {
        List<Bed> occupied = new ArrayList<>();
        for (Bed bed : beds.values()) {
            if (bed.isOccupied()) {
                occupied.add(bed);
            }
        }
        return occupied;
    }

    public int getOccupiedBedCount() {
        int count = 0;
        for (Bed bed : beds.values()) {
            if (bed.isOccupied()) {
                count++;
            }
        }
        return count;
    }

    public int getAvailableBedCount() {
        return TOTAL_BEDS - getOccupiedBedCount();
    }

    public boolean hasAvailableBeds() {
        return getAvailableBedCount() > 0;
    }

    public boolean isFullyOccupied() {
        return getAvailableBedCount() == 0;
    }

    public double getOccupancyPercentage() {
        return (double) getOccupiedBedCount() / TOTAL_BEDS * 100;
    }

    public void displayWardLayout() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("WARD LAYOUT (4 x 5)");
        System.out.println("=".repeat(50));

        int count = 0;
        for (Bed bed : beds.values()) {
            System.out.printf("%-6s ", bed);
            count++;
            if (count % COLS == 0) {
                System.out.println();
            }
        }
        System.out.println("-".repeat(50));
    }

    public void displayAvailableBeds() {
        List<Bed> available = getAvailableBeds();
        System.out.println("\n" + "=".repeat(40));
        System.out.println("AVAILABLE BEDS (" + available.size() + " available)");
        System.out.println("=".repeat(40));
        if (available.isEmpty()) {
            System.out.println("No beds available.");
        } else {
            for (Bed bed : available) {
                System.out.print(bed.getBedId() + " ");
            }
            System.out.println();
        }
    }

    public void displayOccupiedBeds() {
        List<Bed> occupied = getOccupiedBeds();
        System.out.println("\n" + "=".repeat(40));
        System.out.println("OCCUPIED BEDS (" + occupied.size() + " occupied)");
        System.out.println("=".repeat(40));
        if (occupied.isEmpty()) {
            System.out.println("No beds occupied.");
        } else {
            for (Bed bed : occupied) {
                System.out.println(bed.getBedId() + " - Patient: " + bed.getPatientId());
            }
        }
    }

    public Bed getBed(String bedId) {
        return beds.get(bedId.toUpperCase());
    }

    public Bed getBedByPatientId(String patientId) {
        if (patientId == null) {
            return null;
        }
        for (Bed bed : beds.values()) {
            if (patientId.equals(bed.getPatientId())) {
                return bed;
            }
        }
        return null;
    }

    public Collection<Bed> getAllBeds() {
        return Collections.unmodifiableCollection(beds.values());
    }
}
