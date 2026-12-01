package com.example.sakuharian;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.util.UUID;

/**
 * AddTransactionActivity: Form untuk menambahkan transaksi baru.
 * Menerapkan Lifecycle methods, onSaveInstanceState & onRestoreInstanceState agar form tidak hilang saat rotasi.
 */
public class AddTransactionActivity extends AppCompatActivity {

    private static final String TAG = "AddTransactionActivity";

    private EditText etTitle, etAmount;
    private RadioGroup rgType;
    private RadioButton rbIncome;
    private Spinner spinnerCategory;
    private CheckBox cbSettled;
    private Switch switchRoutine;
    private Button btnSelectDate, btnSave;

    private String selectedDate = "20/10/2023"; // Default tanggal

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);
        Log.d(TAG, "onCreate: AddTransactionActivity dimulai");

        // Tombol Up Navigation di App Bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_activity_add_transaction);
        }

        etTitle = findViewById(R.id.etTransactionTitle);
        etAmount = findViewById(R.id.etTransactionAmount);
        rgType = findViewById(R.id.rgTransactionType);
        rbIncome = findViewById(R.id.rbIncome);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        cbSettled = findViewById(R.id.cbSettled);
        switchRoutine = findViewById(R.id.switchRoutine);
        btnSelectDate = findViewById(R.id.btnSelectDate);
        btnSave = findViewById(R.id.btnSave);

        // Mengisi Spinner Kategori menggunakan array dari strings.xml
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.category_array,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        // Event Tombol Pilih Tanggal (Memanggil DatePickerFragment)
        btnSelectDate.setOnClickListener(v -> {
            Log.i(TAG, "btnSelectDate clicked: Menampilkan DatePickerFragment");
            DatePickerFragment datePickerFragment = new DatePickerFragment();
            datePickerFragment.setOnDateSelectedListener(dateString -> {
                selectedDate = dateString;
                btnSelectDate.setText(dateString);
                Log.i(TAG, "Tanggal terpilih: " + dateString);
            });
            datePickerFragment.show(getSupportFragmentManager(), "datePicker");
        });

        // Event Tombol Simpan dengan validasi input kosong
        btnSave.setOnClickListener(v -> saveTransaction());

        // Restore State jika ada savedInstanceState
        if (savedInstanceState != null) {
            onRestoreInstanceState(savedInstanceState);
        }
    }

    private void saveTransaction() {
        String title = etTitle.getText().toString().trim();
        String amountStr = etAmount.getText().toString().trim();

        // Validasi input kosong
        if (title.isEmpty()) {
            Log.w(TAG, "saveTransaction: Judul kosong");
            etTitle.setError(getString(R.string.error_empty_title));
            etTitle.requestFocus();
            return;
        }

        if (amountStr.isEmpty()) {
            Log.w(TAG, "saveTransaction: Nominal kosong");
            etAmount.setError(getString(R.string.error_invalid_amount));
            etAmount.requestFocus();
            return;
        }

        double amount = Double.parseDouble(amountStr);
        if (amount <= 0) {
            Log.w(TAG, "saveTransaction: Nominal <= 0");
            etAmount.setError(getString(R.string.error_invalid_amount));
            etAmount.requestFocus();
            return;
        }

        String type = rbIncome.isChecked() ? "Pemasukan" : "Pengeluaran";
        String category = spinnerCategory.getSelectedItem().toString();
        boolean isSettled = cbSettled.isChecked();
        boolean isRoutine = switchRoutine.isChecked();

        // Membuat objek Transaction unik
        String id = UUID.randomUUID().toString();
        Transaction newTransaction = new Transaction(id, title, amount, type, category, isSettled, isRoutine, selectedDate);

        Log.i(TAG, "saveTransaction: Transaksi berhasil dibuat -> " + title + " (" + amount + ")");
        Toast.makeText(this, R.string.toast_transaction_saved, Toast.LENGTH_SHORT).show();

        // Mengirim kembali hasil ke MainActivity menggunakan setResult
        Intent resultIntent = new Intent();
        resultIntent.putExtra("NEW_TRANSACTION", newTransaction);
        setResult(Activity.RESULT_OK, resultIntent);
        finish();
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart: Activity aktif");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause: Activity dijeda");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy: Activity dihancurkan");
    }

    /**
     * Menyimpan state form saat terjadi rotasi layar (Lifecycle & State).
     */
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        Log.d(TAG, "onSaveInstanceState: Menyimpan state form");
        outState.putString("SAVED_TITLE", etTitle.getText().toString());
        outState.putString("SAVED_AMOUNT", etAmount.getText().toString());
        outState.putBoolean("SAVED_TYPE_INCOME", rbIncome.isChecked());
        outState.putInt("SAVED_CATEGORY_INDEX", spinnerCategory.getSelectedItemPosition());
        outState.putBoolean("SAVED_SETTLED", cbSettled.isChecked());
        outState.putBoolean("SAVED_ROUTINE", switchRoutine.isChecked());
        outState.putString("SAVED_DATE", selectedDate);
    }

    /**
     * Memulihkan state form saat layar selesai dirotasi.
     */
    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        Log.d(TAG, "onRestoreInstanceState: Memulihkan state form");
        etTitle.setText(savedInstanceState.getString("SAVED_TITLE", ""));
        etAmount.setText(savedInstanceState.getString("SAVED_AMOUNT", ""));
        boolean isIncome = savedInstanceState.getBoolean("SAVED_TYPE_INCOME", true);
        if (isIncome) {
            rbIncome.setChecked(true);
        } else {
            RadioButton rbExpense = findViewById(R.id.rbExpense);
            rbExpense.setChecked(true);
        }
        spinnerCategory.setSelection(savedInstanceState.getInt("SAVED_CATEGORY_INDEX", 0));
        cbSettled.setChecked(savedInstanceState.getBoolean("SAVED_SETTLED", true));
        switchRoutine.setChecked(savedInstanceState.getBoolean("SAVED_ROUTINE", false));
        selectedDate = savedInstanceState.getString("SAVED_DATE", "20/10/2023");
        btnSelectDate.setText(selectedDate);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
