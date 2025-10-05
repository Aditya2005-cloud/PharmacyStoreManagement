package com.example.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Medicine implements Comparable<Medicine> {
    private int id;
    private String name;
    private LocalDate expiryDate;
    private double price;
    private int stock;

    @Override
    public int compareTo(Medicine other) {
        return this.expiryDate.compareTo(other.expiryDate);
    }
}
