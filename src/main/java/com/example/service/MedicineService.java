package com.example.service;


import com.example.entity.Medicine;
import com.example.util.DBConnection;

import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

public class MedicineService {
    private TreeSet<Medicine> medicineSet = new TreeSet<>();
    private HashMap<String, Integer> lowStockMap = new HashMap<>();

    public void loadMedicinesFromDB() {
        String query = "SELECT ID, NAME, EXPIRY_DATE, PRICE, STOCK FROM MEDICINE";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Medicine med = new Medicine(
                        rs.getInt("ID"),
                        rs.getString("NAME"),
                        rs.getDate("EXPIRY_DATE").toLocalDate(),
                        rs.getDouble("PRICE"),
                        rs.getInt("STOCK")
                );

                if (med.getExpiryDate().isAfter(LocalDate.now())) {
                    medicineSet.add(med);
                    if (med.getStock() < 10) {
                        lowStockMap.put(med.getName(), med.getStock());
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void displayMedicines() {
        for (Medicine med : medicineSet) {
            System.out.println(med);
        }
    }

    public void displayLowStockItems() {
        for (Map.Entry<String, Integer> entry : lowStockMap.entrySet()) {
            System.out.println("Low stock: " + entry.getKey() + " → " + entry.getValue() + " units");
        }
    }
    public void insertMedicine(Medicine med) {
        String query = "INSERT INTO MEDICINE (ID, NAME, EXPIRY_DATE, PRICE, STOCK) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, med.getId());
            stmt.setString(2, med.getName());
            stmt.setDate(3, Date.valueOf(med.getExpiryDate()));
            stmt.setDouble(4, med.getPrice());
            stmt.setInt(5, med.getStock());

            stmt.executeUpdate();
            System.out.println(" Medicine inserted: " + med.getName());

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public void updateStock(int id, int newStock) {
        String query = "UPDATE MEDICINE SET STOCK = ? WHERE ID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, newStock);
            stmt.setInt(2, id);

            int rows = stmt.executeUpdate();
            System.out.println(rows > 0 ? "Stock updated." : " Medicine not found.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public void deleteExpiredFromDB() {
        String query = "DELETE FROM MEDICINE WHERE EXPIRY_DATE < ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setDate(1, Date.valueOf(LocalDate.now()));
            int rows = stmt.executeUpdate();
            System.out.println("Expired medicines removed from DB: " + rows);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public void cleanExpiredFromMemory() {
        medicineSet.removeIf(med -> med.getExpiryDate().isBefore(LocalDate.now()));
        System.out.println(" Expired medicines removed from memory.");
    }
    public TreeSet<Medicine> getMedicineSet() {
        return medicineSet;
    }

    public HashMap<String, Integer> getLowStockMap() {
        return lowStockMap;
    }

    public void trackLowStock() {
        lowStockMap.clear();
        for (Medicine med : medicineSet) {
            if (med.getStock() < 10) {
                lowStockMap.put(med.getName(), med.getStock());
            }
        }
    }
}
