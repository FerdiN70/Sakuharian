package com.example.sakuharian;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.util.Log;
import android.widget.DatePicker;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import java.util.Calendar;

/**
 * Kelas turunan DialogFragment untuk menampilkan DatePickerDialog.
 */
public class DatePickerFragment extends DialogFragment implements DatePickerDialog.OnDateSetListener {

    private static final String TAG = "DatePickerFragment";

    public interface OnDateSelectedListener {
        void onDateSelected(String dateString);
    }

    private OnDateSelectedListener listener;

    public void setOnDateSelectedListener(OnDateSelectedListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onCreateDialog: Membuat DatePickerDialog");
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        return new DatePickerDialog(requireActivity(), this, year, month, day);
    }

    @Override
    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
        Log.i(TAG, "onDateSet: Tanggal dipilih -> " + dayOfMonth + "-" + (month + 1) + "-" + year);
        // Format tanggal dd/MM/yyyy
        String formattedDate = String.format("%02d/%02d/%d", dayOfMonth, (month + 1), year);
        if (listener != null) {
            listener.onDateSelected(formattedDate);
        }
    }
}
