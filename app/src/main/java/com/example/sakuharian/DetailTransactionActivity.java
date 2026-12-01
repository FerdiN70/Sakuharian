package com.example.sakuharian;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * DetailTransactionActivity: Menampilkan rincian lengkap transaksi
 * serta fitur Implicit Intent (Bagikan Struk & Buka Edukasi Keuangan OJK).
 */
public class DetailTransactionActivity extends AppCompatActivity {

    private static final String TAG = "DetailTransactionAct";

    private TextView tvTitle, tvAmount, tvType, tvCategory, tvDate, tvSettled, tvRoutine, tvSource;
    private Button btnShare, btnEducation;
    private Transaction currentTransaction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_transaction);
        Log.d(TAG, "onCreate: DetailTransactionActivity dimulai");

        // Mengaktifkan tombol Up Navigation di App Bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_activity_detail_transaction);
        }

        // Inisialisasi View
        tvTitle = findViewById(R.id.tvDetailTitle);
        tvAmount = findViewById(R.id.tvDetailAmount);
        tvType = findViewById(R.id.tvDetailType);
        tvCategory = findViewById(R.id.tvDetailCategory);
        tvDate = findViewById(R.id.tvDetailDate);
        tvSettled = findViewById(R.id.tvDetailSettled);
        tvRoutine = findViewById(R.id.tvDetailRoutine);
        tvSource = findViewById(R.id.tvFinancialSource);
        btnShare = findViewById(R.id.btnShareReceipt);
        btnEducation = findViewById(R.id.btnFinancialEducation);

        // Menerima data Transaction dari Explicit Intent putExtra()
        if (getIntent() != null && getIntent().hasExtra("TRANSACTION_DATA")) {
            currentTransaction = (SerializableHelper.getTransaction(getIntent()));
            if (currentTransaction == null) {
                // Fallback jika menggunakan serializable biasa
                currentTransaction = (Transaction) getIntent().getSerializableExtra("TRANSACTION_DATA");
            }
        }

        if (currentTransaction != null) {
            displayTransactionData(currentTransaction);
        }

        // Tombol Bagikan Struk (Implicit Intent ACTION_SEND)
        btnShare.setOnClickListener(v -> shareTransactionReceipt());

        // Tombol Buka Edukasi Keuangan (Implicit Intent ACTION_VIEW)
        btnEducation.setOnClickListener(v -> openFinancialEducation());
    }

    private void displayTransactionData(Transaction t) {
        Log.i(TAG, "displayTransactionData: Menampilkan data untuk -> " + t.getTitle());
        tvTitle.setText(t.getTitle());

        Locale localeID = new Locale("id", "ID");
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(localeID);
        String formattedAmount = formatRupiah.format(t.getAmount());

        if ("Pemasukan".equalsIgnoreCase(t.getType())) {
            tvAmount.setText("+ " + formattedAmount);
            tvAmount.setTextColor(getResources().getColor(R.color.color_income, getTheme()));
        } else {
            tvAmount.setText("- " + formattedAmount);
            tvAmount.setTextColor(getResources().getColor(R.color.color_expense, getTheme()));
        }

        tvType.setText(t.getType());
        tvCategory.setText(t.getCategory());
        tvDate.setText(t.getDate());
        
        tvSettled.setText(t.isSettled() ? R.string.status_settled_true : R.string.status_settled_false);
        tvRoutine.setText(t.isRoutine() ? R.string.status_routine_true : R.string.status_routine_false);
    }

    /**
     * Menggunakan Implicit Intent ACTION_SEND untuk membagikan rincian transaksi.
     */
    private void shareTransactionReceipt() {
        if (currentTransaction == null) return;
        Log.i(TAG, "shareTransactionReceipt: Membagikan struk transaksi");

        String shareText = "=== STRUK TRANSAKSI SAKUHARIAN ===\n" +
                "Judul: " + currentTransaction.getTitle() + "\n" +
                "Nominal: Rp " + currentTransaction.getAmount() + "\n" +
                "Jenis: " + currentTransaction.getType() + "\n" +
                "Kategori: " + currentTransaction.getCategory() + "\n" +
                "Tanggal: " + currentTransaction.getDate() + "\n" +
                "Status: " + (currentTransaction.isSettled() ? "Lunas" : "Belum Lunas") + "\n" +
                "Dicatat via SakuHarian App";

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, "Struk Transaksi SakuHarian");
        intent.putExtra(Intent.EXTRA_TEXT, shareText);

        Intent chooser = Intent.createChooser(intent, getString(R.string.share_chooser_title));
        startActivity(chooser);
    }

    /**
     * Menggunakan Implicit Intent ACTION_VIEW dengan URI https://sikapiuangmu.ojk.go.id
     * disertai pengecekan resolveActivity.
     */
    private void openFinancialEducation() {
        Log.i(TAG, "openFinancialEducation: Membuka link edukasi OJK");
        String url = "https://sikapiuangmu.ojk.go.id";
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));

        PackageManager packageManager = getPackageManager();
        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent);
        } else {
            Log.e(TAG, "openFinancialEducation: Tidak ada aplikasi browser ditemukan");
            Toast.makeText(this, R.string.no_browser_found, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    // Helper internal untuk mengantisipasi serializable casting
    private static class SerializableHelper {
        public static Transaction getTransaction(Intent intent) {
            try {
                return (Transaction) intent.getSerializableExtra("TRANSACTION_DATA");
            } catch (Exception e) {
                return null;
            }
        }
    }
}
