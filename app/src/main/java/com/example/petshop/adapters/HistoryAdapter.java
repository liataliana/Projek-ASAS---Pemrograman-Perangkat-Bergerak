package com.example.petshop.adapters;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import com.example.petshop.R;
import com.example.petshop.database.DatabaseHelper;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {
    private Context context;
    private Cursor cursor;
    private DatabaseHelper dbHelper;

    public HistoryAdapter(Context context, Cursor cursor) {
        this.context = context;
        this.cursor = cursor;
        this.dbHelper = new DatabaseHelper(context);
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        if (cursor.moveToPosition(position)) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
            String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
            int total = cursor.getInt(cursor.getColumnIndexOrThrow("total_amount"));

            holder.tvDate.setText(date);
            holder.tvTotal.setText("Rp " + formatPrice(total));

            holder.btnDetail.setOnClickListener(v -> {
                showTransactionDetail(id);
            });
        }
    }

    private void showTransactionDetail(int transactionId) {
        Cursor detailCursor = dbHelper.getTransactionDetails(transactionId);
        StringBuilder details = new StringBuilder();

        while (detailCursor.moveToNext()) {
            String productName = detailCursor.getString(detailCursor.getColumnIndexOrThrow("product_name"));
            int price = detailCursor.getInt(detailCursor.getColumnIndexOrThrow("price"));
            int quantity = detailCursor.getInt(detailCursor.getColumnIndexOrThrow("quantity"));
            details.append(productName).append(" x").append(quantity).append(" = Rp ").append(formatPrice(price * quantity)).append("\n");
        }
        detailCursor.close();

        new AlertDialog.Builder(context)
                .setTitle("Detail Transaksi")
                .setMessage(details.toString())
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return cursor != null ? cursor.getCount() : 0;
    }

    private String formatPrice(int price) {
        return String.format("%,d", price).replace(",", ".");
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvTotal;
        Button btnDetail;

        public ViewHolder(View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvTotal = itemView.findViewById(R.id.tvTotal);
            btnDetail = itemView.findViewById(R.id.btnDetail);
        }
    }
}