package com.example.petshop.activities;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.petshop.R;
import com.example.petshop.adapters.ProductAdapter;
import com.example.petshop.database.DatabaseHelper;
import com.example.petshop.utils.SessionManager;

public class UserDashboardActivity extends AppCompatActivity {
    private RecyclerView rvProducts;
    private EditText etSearch;
    private ImageButton btnSearch, btnRefresh;
    private LinearLayout btnCartLayout, btnHistoryLayout, btnLogoutLayout;
    private TextView tvWelcome, tvTotalProducts;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private String currentUsername;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        currentUsername = sessionManager.getUserName();
        currentUserId = getUserId(currentUsername);

        // Inisialisasi view
        rvProducts = findViewById(R.id.rvProducts);
        etSearch = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        btnRefresh = findViewById(R.id.btnRefresh);
        tvWelcome = findViewById(R.id.tvWelcome);
        tvTotalProducts = findViewById(R.id.tvTotalProducts);
        btnCartLayout = findViewById(R.id.btnCartLayout);
        btnHistoryLayout = findViewById(R.id.btnHistoryLayout);
        btnLogoutLayout = findViewById(R.id.btnLogoutLayout);

        tvWelcome.setText("Selamat datang, " + currentUsername + "!");

        // Setup RecyclerView
        rvProducts.setLayoutManager(new LinearLayoutManager(this));
        rvProducts.setHasFixedSize(true);

        loadProducts();

        // Tombol Search
        btnSearch.setOnClickListener(v -> searchProducts());

        // Tombol Refresh
        btnRefresh.setOnClickListener(v -> {
            etSearch.setText("");
            loadProducts();
        });

        // Tombol Keranjang
        btnCartLayout.setOnClickListener(v -> {
            startActivity(new Intent(UserDashboardActivity.this, CartActivity.class));
        });

        // Tombol Riwayat
        btnHistoryLayout.setOnClickListener(v -> {
            startActivity(new Intent(UserDashboardActivity.this, HistoryActivity.class));
        });

        // Tombol Logout
        btnLogoutLayout.setOnClickListener(v -> {
            new AlertDialog.Builder(UserDashboardActivity.this)
                    .setTitle("Logout")
                    .setMessage("Apakah Anda yakin ingin logout?")
                    .setPositiveButton("Ya", (dialog, which) -> {
                        sessionManager.logout();
                        startActivity(new Intent(UserDashboardActivity.this, LoginActivity.class));
                        finish();
                    })
                    .setNegativeButton("Tidak", null)
                    .show();
        });
    }

    private void loadProducts() {
        Cursor productCursor = dbHelper.getAllProducts();
        int count = productCursor.getCount();
        tvTotalProducts.setText("Tersedia " + count + " produk");

        // isAdmin = false, tombol Beli MUNCUL untuk user
        ProductAdapter productAdapter = new ProductAdapter(this, productCursor, false, new ProductAdapter.ProductActionListener() {
            @Override
            public void onView(int productId) {
                Intent intent = new Intent(UserDashboardActivity.this, ProductDetailActivity.class);
                intent.putExtra("product_id", productId);
                startActivity(intent);
            }

            @Override
            public void onBuy(int productId) {
                addToCart(productId);
            }
        });

        rvProducts.setAdapter(productAdapter);
    }

    private void searchProducts() {
        String keyword = etSearch.getText().toString().trim();

        if (keyword.isEmpty()) {
            loadProducts();
            return;
        }

        Cursor productCursor = dbHelper.searchProducts(keyword);
        int count = productCursor.getCount();

        if (count == 0) {
            tvTotalProducts.setText("Hasil pencarian \"" + keyword + "\": 0 produk");
            Toast.makeText(this, "Produk \"" + keyword + "\" tidak ditemukan", Toast.LENGTH_SHORT).show();
        } else {
            tvTotalProducts.setText("Hasil pencarian \"" + keyword + "\": " + count + " produk");
        }

        ProductAdapter productAdapter = new ProductAdapter(this, productCursor, false, new ProductAdapter.ProductActionListener() {
            @Override
            public void onView(int productId) {
                Intent intent = new Intent(UserDashboardActivity.this, ProductDetailActivity.class);
                intent.putExtra("product_id", productId);
                startActivity(intent);
            }

            @Override
            public void onBuy(int productId) {
                addToCart(productId);
            }
        });

        rvProducts.setAdapter(productAdapter);
    }

    private void addToCart(int productId) {
        Cursor cursor = dbHelper.getProductById(productId);
        if (cursor.moveToFirst()) {
            String productName = cursor.getString(cursor.getColumnIndexOrThrow("name"));
            int price = cursor.getInt(cursor.getColumnIndexOrThrow("price"));
            dbHelper.addToCart(currentUserId, productId, productName, price);
            Toast.makeText(this, productName + " ditambahkan ke keranjang", Toast.LENGTH_SHORT).show();
        }
        cursor.close();
    }

    private int getUserId(String username) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM users WHERE username=?", new String[]{username});
        int id = 0;
        if (cursor.moveToFirst()) {
            id = cursor.getInt(0);
        }
        cursor.close();
        return id;
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }
}