package com.example.sakuharian;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Adapter RecyclerView untuk menampilkan daftar transaksi pada MainActivity.
 */
public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    private Context context;
    private List<Transaction> transactionList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onDetailClick(Transaction transaction);
        void onDeleteClick(Transaction transaction);
    }

    public TransactionAdapter(Context context, List<Transaction> transactionList, OnItemClickListener listener) {
        this.context = context;
        this.transactionList = transactionList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        Transaction transaction = transactionList.get(position);
        holder.tvTitle.setText(transaction.getTitle());
        holder.tvCategoryAndDate.setText(transaction.getCategory() + " • " + transaction.getDate());

        // Format mata uang Rupiah
        Locale localeID = new Locale("in", "ID");
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(localeID);
        String formattedAmount = formatRupiah.format(transaction.getAmount());

        if ("Pemasukan".equalsIgnoreCase(transaction.getType())) {
            holder.tvAmount.setText("+ " + formattedAmount);
            holder.tvAmount.setTextColor(context.getResources().getColor(R.color.color_income));
            holder.ivIcon.setImageResource(R.drawable.ic_income);
        } else {
            holder.tvAmount.setText("- " + formattedAmount);
            holder.tvAmount.setTextColor(context.getResources().getColor(R.color.color_expense));
            holder.ivIcon.setImageResource(R.drawable.ic_expense);
        }

        // PopupMenu pada ikon titik tiga (More Options)
        holder.ivMore.setOnClickListener(v -> {
            android.widget.PopupMenu popupMenu = new android.widget.PopupMenu(context, holder.ivMore);
            popupMenu.inflate(R.menu.menu_item_options);
            popupMenu.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.action_detail) {
                    if (listener != null) listener.onDetailClick(transaction);
                    return true;
                } else if (itemId == R.id.action_delete) {
                    if (listener != null) listener.onDeleteClick(transaction);
                    return true;
                }
                return false;
            });
            popupMenu.show();
        });
    }

    @Override
    public int getItemCount() {
        return transactionList != null ? transactionList.size() : 0;
    }

    public static class TransactionViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon, ivMore;
        TextView tvTitle, tvCategoryAndDate, tvAmount;

        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.ivTransactionIcon);
            ivMore = itemView.findViewById(R.id.ivMoreOptions);
            tvTitle = itemView.findViewById(R.id.tvTransactionTitle);
            tvCategoryAndDate = itemView.findViewById(R.id.tvTransactionCategoryAndDate);
            tvAmount = itemView.findViewById(R.id.tvTransactionAmount);
        }
    }
}
