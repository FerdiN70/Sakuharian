package com.example.sakuharian;

import java.io.Serializable;

/**
 * Kelas Model untuk merepresentasikan data Transaksi (Pemasukan / Pengeluaran).
 * Mengimplementasikan Serializable agar dapat dikirim melalui Intent antar Activity.
 */
public class Transaction implements Serializable {
    private String id;
    private String title;
    private double amount;
    private String type; // "Pemasukan" atau "Pengeluaran"
    private String category;
    private boolean isSettled; // Status Lunas / Terverifikasi
    private boolean isRoutine; // Status Transaksi Rutin
    private String date;

    public Transaction(String id, String title, double amount, String type, String category, boolean isSettled, boolean isRoutine, String date) {
        this.id = id;
        this.title = title;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.isSettled = isSettled;
        this.isRoutine = isRoutine;
        this.date = date;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isSettled() {
        return isSettled;
    }

    public void setSettled(boolean settled) {
        isSettled = settled;
    }

    public boolean isRoutine() {
        return isRoutine;
    }

    public void setRoutine(boolean routine) {
        isRoutine = routine;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
