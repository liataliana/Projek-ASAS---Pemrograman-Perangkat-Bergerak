package com.example.petshop.activities;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.petshop.R;
import com.example.petshop.adapters.CartAdapter;
import com.example.petshop.database.DatabaseHelper;
import com.example.petshop.utils.SessionManager;

public class CartActivity extends AppCompatActivity {
    private RecyclerView rvCart;
    private TextView tvTotal, tvEmpty;
    private Button btnCheckout, btnBack;
    private LinearLayout llCheckout;
    private View divider;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private int userId;
    private int totalHarga = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        userId = getUserId(sessionManager.getUserName());

        rvCart = findViewById(R.id.rvCart);
        tvTotal = findViewById(R.id.tvTotal);
        tvEmpty = findViewById(R.id.tvEmpty);
        btnCheckout = findViewById(R.id.btnCheckout);
        btnBack = findViewById(R.id.btnBack);
        llCheckout = findViewById(R.id.llCheckout);
        divider = findViewById(R.id.divider);

        rvCart.setLayoutManager(new LinearLayoutManager(this));

        loadCart();

        btnCheckout.setOnClickListener(v -> checkout());
        btnBack.setOnClickListener(v -> finish());
    }

    private void loadCart() {
        Cursor cartCursor = dbHelper.getCart(userId);
        int count = cartCursor.getCount();

        if (count == 0) {
            // Keranjang kosong
            tvEmpty.setVisibility(View.VISIBLE);
            rvCart.setVisibility(View.GONE);
            llCheckout.setVisibility(View.GONE);
            divider.setVisibility(View.GONE);
        } else {
            // Keranjang ada isinya
            tvEmpty.setVisibility(View.GONE);
            rvCart.setVisibility(View.VISIBLE);
            llCheckout.setVisibility(View.VISIBLE);
            divider.setVisibility(View.VISIBLE);

            calculateTotal();

            CartAdapter adapter = new CartAdapter(this, cartCursor, userId, new CartAdapter.CartListener() {
                @Override
                public void onQuantityChanged() {
                    loadCart();
                }

                @Override
                public void onItemRemoved() {
                    loadCart();
                }
            });
            rvCart.setAdapter(adapter);
        }
    }

    private void calculateTotal() {
        totalHarga = 0;
        Cursor cursor = dbHelper.getCart(userId);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                int price = cursor.getInt(cursor.getColumnIndexOrThrow("price"));
                int quantity = cursor.getInt(cursor.getColumnIndexOrThrow("quantity"));
                totalHarga += price * quantity;
            }
            cursor.close();
        }
        tvTotal.setText("Total: Rp " + formatPrice(totalHarga));
    }

    private void checkout() {
        new AlertDialog.Builder(this)
                .setTitle("Checkout")
                .setMessage("Total belanja: Rp " + formatPrice(totalHarga) + "\n\nLanjutkan pembayaran?")
                .setPositiveButton("Ya", (dialog, which) -> {
                    boolean success = dbHelper.checkout(userId, sessionManager.getUserName(), totalHarga);
                    if (success) {
                        Toast.makeText(this, "Checkout berhasil!\nTotal: Rp " + formatPrice(totalHarga), Toast.LENGTH_LONG).show();
                        loadCart(); // Refresh keranjang (jadinya kosong)
                    } else {
                        Toast.makeText(this, "Checkout gagal!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Tidak", null)
                .show();
    }

    private String formatPrice(int price) {
        return String.format("%,d", price).replace(",", ".");
    }

    private int getUserId(String username) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        int id = 0;
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT id FROM users WHERE username=?", new String[]{username});
            if (cursor.moveToFirst()) {
                id = cursor.getInt(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return id;
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCart();
    }
}