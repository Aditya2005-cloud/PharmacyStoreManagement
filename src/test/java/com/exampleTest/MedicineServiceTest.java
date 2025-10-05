package com.exampleTest;

import com.example.entity.Medicine;
import com.example.service.MedicineService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class MedicineServiceTest {

    private MedicineService service;

    @BeforeEach
    public void setup() {
        service = new MedicineService();

        // Manually populate TreeSet for testing
        service.getMedicineSet().add(new Medicine(1, "Aspirin", LocalDate.of(2026, 1, 1), 10.0, 5));
        service.getMedicineSet().add(new Medicine(2, "ExpiredMed", LocalDate.of(2020, 1, 1), 5.0, 20));
        service.getMedicineSet().add(new Medicine(3, "Paracetamol", LocalDate.of(2025, 12, 31), 12.0, 50));
    }

    @Test
    public void testLowStockTracking() {
        service.trackLowStock();
        assertTrue(service.getLowStockMap().containsKey("Aspirin"));
        assertEquals(5, service.getLowStockMap().get("Aspirin"));
    }

    @Test
    public void testExpiredMedicineRemoval() {
        service.cleanExpiredFromMemory();
        assertFalse(service.getMedicineSet().stream()
                .anyMatch(med -> med.getName().equals("ExpiredMed")));
    }

    @Test
    public void testMedicineSortingByExpiry() {
        Medicine first = service.getMedicineSet().first();
        Medicine last = service.getMedicineSet().last();
        assertTrue(first.getExpiryDate().isBefore(last.getExpiryDate()));
    }
}

