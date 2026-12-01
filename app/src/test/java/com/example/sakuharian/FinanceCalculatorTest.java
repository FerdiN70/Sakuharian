package com.example.sakuharian;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Kelas Unit Testing JUnit4 untuk menguji metode-metode di FinanceCalculator.java
 */
public class FinanceCalculatorTest {

    private List<Transaction> testTransactions;

    @Before
    public void setUp() {
        testTransactions = new ArrayList<>();
        // Tambahkan dummy data untuk pengujian
        testTransactions.add(new Transaction("1", "Gaji", 5000000.0, "Pemasukan", "Gaji", true, true, "01-10-2023"));
        testTransactions.add(new Transaction("2", "Makan Siang", 50000.0, "Pengeluaran", "Makan & Minum", true, false, "02-10-2023"));
        testTransactions.add(new Transaction("3", "Transport", 100000.0, "Pengeluaran", "Transportasi", true, false, "03-10-2023"));
    }

    @Test
    public void testCalculateTotalIncome() {
        double expectedIncome = 5000000.0;
        double actualIncome = FinanceCalculator.calculateTotalIncome(testTransactions);
        assertEquals("Total pemasukan harus sesuai", expectedIncome, actualIncome, 0.001);
    }

    @Test
    public void testCalculateTotalExpense() {
        double expectedExpense = 150000.0;
        double actualExpense = FinanceCalculator.calculateTotalExpense(testTransactions);
        assertEquals("Total pengeluaran harus sesuai", expectedExpense, actualExpense, 0.001);
    }

    @Test
    public void testCalculateBalance() {
        double expectedBalance = 5000000.0 - 150000.0;
        double actualBalance = FinanceCalculator.calculateBalance(testTransactions);
        assertEquals("Sisa saldo harus sesuai", expectedBalance, actualBalance, 0.001);
    }
}
