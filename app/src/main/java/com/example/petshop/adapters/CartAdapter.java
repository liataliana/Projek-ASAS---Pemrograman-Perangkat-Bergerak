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

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {
    private Context context;
    private Cursor cursor;
    private int userId;
    private DatabaseHelper dbHelper;
    private CartListener listener;

    public interface CartListener {
        void onQuantityChanged();
        void onItemRemoved();
    }

    public CartAdapter(Context context, Cursor cursor, int userId, CartListener listener) {
        this.context = context;
        this.cursor = cursor;
        this.userId = userId;
        this.dbHelper = new DatabaseHelper(context);
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        if (cursor.moveToPosition(position)) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
            String name = cursor.getString(cursor.getColumnIndexOrThrow("product_name"));
            int price = cursor.getInt(cursor.getColumnIndexOrThrow("price"));
            int quantity = cursor.getInt(cursor.getColumnIndexOrThrow("quantity"));

            holder.tvName.setText(name);
            holder.tvPrice.setText("Rp " + formatPrice(price));
            holder.tvQuantity.setText("Jumlah: " + quantity);
            holder.tvSubtotal.setText("Subtotal: Rp " + formatPrice(price * quantity));

            holder.btnMinus.setOnClickListener(v -> {
                if (quantity > 1) {
                    dbHelper.updateCartQuantity(id, quantity - 1);
                    if (listener != null) listener.onQuantityChanged();
                }
            });

            holder.btnPlus.setOnClickListener(v -> {
                dbHelper.updateCartQuantity(id, quantity + 1);
                if (listener != null) listener.onQuantityChanged();
            });

            holder.btnDelete.setOnClickListener(v -> {
                new AlertDialog.Builder(context)
                        .setTitle("Hapus")
                        .setMessage("Hapus " + name + " dari keranjang?")
                        .setPositiveButton("Ya", (dialog, which) -> {
                            dbHelper.removeFromCart(id);
                            if (listener != null) listener.onItemRemoved();
                        })
                        .setNegativeButton("Tidak", null)
                        .show();
            });
        }
    }

    @Override
    public int getItemCount() {
        return cursor != null ? cursor.getCount() : 0;
    }

    private String formatPrice(int price) {
        return String.format("%,d", price).replace(",", ".");
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice, tvQuantity, tvSubtotal;
        Button btnMinus, btnPlus, btnDelete;

        public ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvSubtotal = itemView.findViewById(R.id.tvSubtotal);
            btnMinus = itemView.findViewById(R.id.btnMinus);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}