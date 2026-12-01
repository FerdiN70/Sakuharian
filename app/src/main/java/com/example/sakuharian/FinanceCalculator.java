package com.example.sakuharian;

import java.util.List;

/**
 * Kelas Helper untuk melakukan perhitungan keuangan secara matematis:
 * Total Pemasukan, Total Pengeluaran, dan Sisa Saldo.
 */
public class FinanceCalculator {

    /**
     * Menghitung total seluruh pemasukan dari daftar transaksi.
     */
    public static double calculateTotalIncome(List<Transaction> transactions) {
        double totalIncome = 0.0;
        if (transactions != null) {
            for (Transaction t : transactions) {
                if ("Pemasukan".equalsIgnoreCase(t.getType())) {
                    totalIncome += t.getAmount();
                }
            }
        }
        return totalIncome;
    }

    /**
     * Menghitung total seluruh pengeluaran dari daftar transaksi.
     */
    public static double calculateTotalExpense(List<Transaction> transactions) {
        double totalExpense = 0.0;
        if (transactions != null) {
            for (Transaction t : transactions) {
                if ("Pengeluaran".equalsIgnoreCase(t.getType())) {
                    totalExpense += t.getAmount();
                }
            }
        }
        return totalExpense;
    }

    /**
     * Menghitung sisa saldo (Total Pemasukan dikurangi Total Pengeluaran).
     */
    public static double calculateBalance(List<Transaction> transactions) {
        double income = calculateTotalIncome(transactions);
        double expense = calculateTotalExpense(transactions);
        return income - expense;
    }
}
