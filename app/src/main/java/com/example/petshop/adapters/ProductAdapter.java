package com.example.petshop.adapters;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.petshop.R;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {
    private Context context;
    private Cursor cursor;
    private boolean isAdmin;
    private ProductActionListener listener;

    public interface ProductActionListener {
        void onView(int productId);
        void onBuy(int productId);
    }

    public ProductAdapter(Context context, Cursor cursor, boolean isAdmin, ProductActionListener listener) {
        this.context = context;
        this.cursor = cursor;
        this.isAdmin = isAdmin;
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        if (cursor != null && cursor.moveToPosition(position)) {
            final int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
            String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
            int price = cursor.getInt(cursor.getColumnIndexOrThrow("price"));
            String category = cursor.getString(cursor.getColumnIndexOrThrow("category"));
            String imageName = cursor.getString(cursor.getColumnIndexOrThrow("image"));

            holder.tvName.setText(name);
            holder.tvPrice.setText("Rp " + formatPrice(price));
            holder.tvCategory.setText(category);

            // Set emoji icon berdasarkan nama image
            holder.tvProductIcon.setText(getEmojiIcon(imageName));

            // Tombol Beli hanya untuk USER (bukan admin)
            if (!isAdmin) {
                holder.btnBuy.setVisibility(View.VISIBLE);
                holder.btnBuy.setOnClickListener(v -> {
                    if (listener != null) listener.onBuy(id);
                });
            } else {
                holder.btnBuy.setVisibility(View.GONE);
            }

            // Klik item untuk lihat detail
            holder.itemView.setOnClickListener(v -> {
                if (listener != null) listener.onView(id);
            });
        }
    }

    private String getEmojiIcon(String imageName) {
        if (imageName == null) return "🐾";

        switch (imageName.toLowerCase()) {
            case "dog": return "🐶";
            case "cat": return "🐱";
            case "bird": return "🐦";
            case "fish": return "🐟";
            case "rabbit": return "🐰";
            case "hamster": return "🐹";
            case "turtle": return "🐢";
            case "snake": return "🐍";
            case "frog": return "🐸";
            case "horse": return "🐴";
            case "parrot": return "🦜";
            case "lizard": return "🦎";
            case "mouse": return "🐭";
            case "octopus": return "🐙";
            case "bee": return "🐝";
            case "ladybug": return "🐞";
            case "butterfly": return "🦋";
            default: return "🐾";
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
        TextView tvName, tvPrice, tvCategory, tvProductIcon;
        Button btnBuy;

        public ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvProductIcon = itemView.findViewById(R.id.tvProductIcon);
            btnBuy = itemView.findViewById(R.id.btnBuy);
        }
    }
}