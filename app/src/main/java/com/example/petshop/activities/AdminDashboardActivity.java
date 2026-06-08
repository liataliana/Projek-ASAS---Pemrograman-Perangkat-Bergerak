package com.example.petshop.activities;

import android.content.Intent;
import android.database.Cursor;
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

public class AdminDashboardActivity extends AppCompatActivity {
    private RecyclerView rvProducts;
    private EditText etSearch;
    private ImageButton btnSearch, btnRefresh;
    private Button btnAddProduct, btnLogout;
    private TextView tvTotalProducts, tvWelcome;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private String currentUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        currentUsername = sessionManager.getUserName();

        // Inisialisasi view
        rvProducts = findViewById(R.id.rvProducts);
        etSearch = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        btnRefresh = findViewById(R.id.btnRefresh);
        btnAddProduct = findViewById(R.id.btnAddProduct);
        btnLogout = findViewById(R.id.btnLogout);
        tvTotalProducts = findViewById(R.id.tvTotalProducts);
        tvWelcome = findViewById(R.id.tvWelcome);

        tvWelcome.setText("Selamat datang, Admin " + currentUsername + "!");

        // Setup RecyclerView
        rvProducts.setLayoutManager(new LinearLayoutManager(this));
        rvProducts.setHasFixedSize(true);

        loadProducts();

        // Tombol Tambah Produk
        btnAddProduct.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, AddEditProductActivity.class);
            intent.putExtra("mode", "add");
            startActivity(intent);
        });

        // Tombol Search
        btnSearch.setOnClickListener(v -> searchProducts());

        // Tombol Refresh
        btnRefresh.setOnClickListener(v -> {
            etSearch.setText("");
            loadProducts();
        });

        // Tombol Logout
        btnLogout.setOnClickListener(v -> {
            new AlertDialog.Builder(AdminDashboardActivity.this)
                    .setTitle("Logout")
                    .setMessage("Apakah Anda yakin ingin logout?")
                    .setPositiveButton("Ya", (dialog, which) -> {
                        sessionManager.logout();
                        startActivity(new Intent(AdminDashboardActivity.this, LoginActivity.class));
                        finish();
                    })
                    .setNegativeButton("Tidak", null)
                    .show();
        });
    }

    private void loadProducts() {
        Cursor productCursor = dbHelper.getAllProducts();
        int count = productCursor.getCount();

        if (count == 0) {
            tvTotalProducts.setText("Total Produk: 0");
        } else {
            tvTotalProducts.setText("Total Produk: " + count);
        }

        // isAdmin = true, tombol Beli TIDAK muncul
        ProductAdapter productAdapter = new ProductAdapter(this, productCursor, true, new ProductAdapter.ProductActionListener() {
            @Override
            public void onView(int productId) {
                Intent intent = new Intent(AdminDashboardActivity.this, ProductDetailActivity.class);
                intent.putExtra("product_id", productId);
                startActivity(intent);
            }

            @Override
            public void onBuy(int productId) {
                // Tidak akan dipanggil karena tombol Beli tidak muncul untuk admin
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

        ProductAdapter productAdapter = new ProductAdapter(this, productCursor, true, new ProductAdapter.ProductActionListener() {
            @Override
            public void onView(int productId) {
                Intent intent = new Intent(AdminDashboardActivity.this, ProductDetailActivity.class);
                intent.putExtra("product_id", productId);
                startActivity(intent);
            }

            @Override
            public void onBuy(int productId) {
                // Tidak akan dipanggil
            }
        });

        rvProducts.setAdapter(productAdapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }
}