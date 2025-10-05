package com.example.controller;
import com.example.entity.Medicine;
import com.example.service.MedicineService;

import java.time.LocalDate;

import java.util.Scanner;

public class PharmacyController {
    public static void main(String[] args) {
        MedicineService service = new MedicineService();
        Scanner scanner = new Scanner(System.in);

        service.loadMedicinesFromDB();
        service.cleanExpiredFromMemory();
        service.deleteExpiredFromDB();

        System.out.println("Available Medicines:");
        service.displayMedicines();

        System.out.println("\nLow Stock Alerts:");
        service.displayLowStockItems();

        System.out.println("\n Insert New Medicine");
        System.out.print("Enter ID: ");
        int id = scanner.nextInt();
        scanner.nextLine(); // consume newline

        System.out.print("Enter Name: ");
        String name = scanner.nextLine();

        System.out.print("Enter Expiry Date (YYYY-MM-DD): ");
        String expiryInput = scanner.nextLine();
        LocalDate expiryDate = LocalDate.parse(expiryInput);

        System.out.print("Enter Price: ");
        double price = scanner.nextDouble();

        System.out.print("Enter Stock: ");
        int stock = scanner.nextInt();

        Medicine newMed = new Medicine(id, name, expiryDate, price, stock);
        service.insertMedicine(newMed);

        System.out.println("\n📦 Updated Medicines:");
        service.loadMedicinesFromDB(); // reload to include new entry
        service.displayMedicines();
    }
}
