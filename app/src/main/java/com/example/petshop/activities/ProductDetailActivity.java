package com.example.petshop.activities;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.petshop.R;
import com.example.petshop.database.DatabaseHelper;
import com.example.petshop.utils.SessionManager;

public class ProductDetailActivity extends AppCompatActivity {
    private TextView tvName, tvPrice, tvCategory, tvDescription, tvProductIcon;
    private Button btnBack, btnEdit, btnDelete;
    private LinearLayout llAdminButtons;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private int productId;
    private boolean isAdmin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        String role = sessionManager.getUserRole();
        isAdmin = role != null && role.equals("admin");

        // Inisialisasi view
        tvName = findViewById(R.id.tvName);
        tvPrice = findViewById(R.id.tvPrice);
        tvCategory = findViewById(R.id.tvCategory);
        tvDescription = findViewById(R.id.tvDescription);
        tvProductIcon = findViewById(R.id.tvProductIcon);
        btnBack = findViewById(R.id.btnBack);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        llAdminButtons = findViewById(R.id.llAdminButtons);

        productId = getIntent().getIntExtra("product_id", -1);

        // Hanya tampilkan tombol Edit & Hapus jika Admin
        if (isAdmin) {
            llAdminButtons.setVisibility(LinearLayout.VISIBLE);
        } else {
            llAdminButtons.setVisibility(LinearLayout.GONE);
        }

        btnBack.setOnClickListener(v -> finish());

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(ProductDetailActivity.this, AddEditProductActivity.class);
            intent.putExtra("mode", "edit");
            intent.putExtra("product_id", productId);
            startActivity(intent);
        });

        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProductDetail();
    }

    private void loadProductDetail() {
        if (productId == -1) return;

        Cursor cursor = dbHelper.getProductById(productId);
        if (cursor.moveToFirst()) {
            String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
            int price = cursor.getInt(cursor.getColumnIndexOrThrow("price"));
            String category = cursor.getString(cursor.getColumnIndexOrThrow("category"));
            String description = cursor.getString(cursor.getColumnIndexOrThrow("description"));
            String imageName = cursor.getString(cursor.getColumnIndexOrThrow("image"));

            tvName.setText(name);
            tvPrice.setText("Rp " + formatPrice(price));
            tvCategory.setText(category);

            if (description != null && !description.isEmpty()) {
                tvDescription.setText(description);
            } else {
                tvDescription.setText("Tidak ada deskripsi");
            }

            // Set emoji icon
            tvProductIcon.setText(getEmojiIcon(imageName));
        }
        cursor.close();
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

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Produk")
                .setMessage("Apakah Anda yakin ingin menghapus produk \"" + tvName.getText().toString() + "\"?")
                .setPositiveButton("Ya", (dialog, which) -> {
                    dbHelper.deleteProduct(productId);
                    Toast.makeText(this, "Produk berhasil dihapus", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Tidak", null)
                .show();
    }

    private String formatPrice(int price) {
        return String.format("%,d", price).replace(",", ".");
    }
}