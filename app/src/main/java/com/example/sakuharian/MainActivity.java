package com.example.sakuharian;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * MainActivity: Aktivitas utama aplikasi SakuHarian.
 * Memuat CardView ringkasan keuangan, RecyclerView daftar transaksi, FloatingActionButton,
 * Options Menu ("Reset Semua Data", "Tentang Aplikasi"), dan AlertDialog konfirmasi.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    // ArrayList statis di memori untuk menyimpan daftar transaksi sementara
    private static List<Transaction> transactionList = new ArrayList<>();

    private TextView tvTotalBalance, tvTotalIncome, tvTotalExpense, tvEmptyState;
    private RecyclerView recyclerView;
    private TransactionAdapter transactionAdapter;
    private FloatingActionButton fabAdd;

    // ActivityResultLauncher untuk menerima hasil dari AddTransactionActivity (Explicit Intent)
    private ActivityResultLauncher<Intent> addTransactionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Log.d(TAG, "onCreate: MainActivity dimulai");

        // Inisialisasi View
        tvTotalBalance = findViewById(R.id.tvTotalBalance);
        tvTotalIncome = findViewById(R.id.tvTotalIncome);
        tvTotalExpense = findViewById(R.id.tvTotalExpense);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        recyclerView = findViewById(R.id.recyclerViewTransactions);
        fabAdd = findViewById(R.id.fabAddTransaction);

        // Konfigurasi RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        transactionAdapter = new TransactionAdapter(this, transactionList, new TransactionAdapter.OnItemClickListener() {
            @Override
            public void onDetailClick(Transaction transaction) {
                // Membuka DetailTransactionActivity dengan Explicit Intent dan putExtra()
                Log.i(TAG, "onDetailClick: Membuka detail untuk -> " + transaction.getTitle());
                Intent intent = new Intent(MainActivity.this, DetailTransactionActivity.class);
                intent.putExtra("TRANSACTION_DATA", transaction);
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Transaction transaction) {
                // Menampilkan AlertDialog konfirmasi hapus transaksi
                showDeleteConfirmationDialog(transaction);
            }
        });
        recyclerView.setAdapter(transactionAdapter);

        // Mendaftarkan ActivityResultLauncher
        addTransactionLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Transaction newTx = (Transaction) result.getData().getSerializableExtra("NEW_TRANSACTION");
                        if (newTx != null) {
                            transactionList.add(0, newTx); // Tambahkan ke urutan paling atas
                            transactionAdapter.notifyItemInserted(0);
                            recyclerView.scrollToPosition(0);
                            updateFinancialSummary();
                            Log.i(TAG, "ActivityResult: Transaksi baru ditambahkan -> " + newTx.getTitle());
                        }
                    }
                }
        );

        // Event FAB untuk membuka AddTransactionActivity
        fabAdd.setOnClickListener(v -> {
            Log.i(TAG, "FAB diklik: Membuka AddTransactionActivity");
            Intent intent = new Intent(MainActivity.this, AddTransactionActivity.class);
            addTransactionLauncher.launch(intent);
        });

        // Update tampilan ringkasan awal
        updateFinancialSummary();
    }

    // Helper method untuk menggantikan MainActivity.java_this_placeholder()
    private Class<?> getDetailActivityClass() {
        return DetailTransactionActivity.class;
    }

    /**
     * Memperbarui tampilan CardView ringkasan keuangan dan status empty state.
     */
    private void updateFinancialSummary() {
        double totalIncome = FinanceCalculator.calculateTotalIncome(transactionList);
        double totalExpense = FinanceCalculator.calculateTotalExpense(transactionList);
        double balance = FinanceCalculator.calculateBalance(transactionList);

        Locale localeID = new Locale("id", "ID");
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(localeID);

        tvTotalIncome.setText(formatRupiah.format(totalIncome));
        tvTotalExpense.setText(formatRupiah.format(totalExpense));
        tvTotalBalance.setText(formatRupiah.format(balance));

        if (transactionList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
        Log.d(TAG, "updateFinancialSummary: Saldo = " + balance);
    }

    /**
     * Menampilkan AlertDialog konfirmasi sebelum menghapus satu transaksi.
     */
    private void showDeleteConfirmationDialog(Transaction transaction) {
        Log.d(TAG, "showDeleteConfirmationDialog: Menampilkan dialog hapus");
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(R.string.dialog_delete_message)
                .setPositiveButton(R.string.dialog_button_yes, (dialog, which) -> {
                    int index = transactionList.indexOf(transaction);
                    if (index != -1) {
                        transactionList.remove(index);
                        transactionAdapter.notifyItemRemoved(index);
                        updateFinancialSummary();
                        Toast.makeText(MainActivity.this, R.string.toast_transaction_deleted, Toast.LENGTH_SHORT).show();
                        Log.i(TAG, "Transaksi dihapus: " + transaction.getTitle());
                    }
                })
                .setNegativeButton(R.string.dialog_button_cancel, null)
                .show();
    }

    /**
     * Menampilkan AlertDialog konfirmasi sebelum mereset semua data transaksi.
     */
    private void showResetConfirmationDialog() {
        Log.d(TAG, "showResetConfirmationDialog: Menampilkan dialog reset semua data");
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_reset_title)
                .setMessage(R.string.dialog_reset_message)
                .setPositiveButton(R.string.dialog_button_yes, (dialog, which) -> {
                    transactionList.clear();
                    transactionAdapter.notifyDataSetChanged();
                    updateFinancialSummary();
                    Toast.makeText(MainActivity.this, R.string.toast_all_data_reset, Toast.LENGTH_SHORT).show();
                    Log.i(TAG, "Semua data transaksi telah direset");
                })
                .setNegativeButton(R.string.dialog_button_cancel, null)
                .show();
    }

    /**
     * Menampilkan AlertDialog informasi tentang aplikasi.
     */
    private void showAboutDialog() {
        Log.d(TAG, "showAboutDialog: Menampilkan dialog tentang aplikasi");
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_about_title)
                .setMessage(R.string.dialog_about_message)
                .setPositiveButton(R.string.dialog_button_close, null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_reset) {
            showResetConfirmationDialog();
            return true;
        } else if (id == R.id.action_about) {
            showAboutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Stub method untuk placeholder kompiler jika dibutuhkan
    private static class java_this_placeholder {
        public static Class<?> class_() {
            return null;
        }
    }
}
