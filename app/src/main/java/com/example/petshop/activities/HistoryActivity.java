package com.example.petshop.activities;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.petshop.R;
import com.example.petshop.adapters.HistoryAdapter;
import com.example.petshop.database.DatabaseHelper;
import com.example.petshop.utils.SessionManager;

public class HistoryActivity extends AppCompatActivity {
    private RecyclerView rvHistory;
    private TextView tvTotalSpent, tvEmpty;
    private Button btnBack;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        userId = getUserId(sessionManager.getUserName());

        rvHistory = findViewById(R.id.rvHistory);
        tvTotalSpent = findViewById(R.id.tvTotalSpent);
        tvEmpty = findViewById(R.id.tvEmpty);
        btnBack = findViewById(R.id.btnBack);

        rvHistory.setLayoutManager(new LinearLayoutManager(this));

        loadHistory();

        btnBack.setOnClickListener(v -> finish());
    }

    private void loadHistory() {
        int totalSpent = dbHelper.getTotalSpent(userId);
        tvTotalSpent.setText("Total Pengeluaran: Rp " + formatPrice(totalSpent));

        Cursor historyCursor = dbHelper.getUserTransactions(userId);

        if (historyCursor == null || historyCursor.getCount() == 0) {
            tvEmpty.setVisibility(TextView.VISIBLE);
            rvHistory.setVisibility(RecyclerView.GONE);
        } else {
            tvEmpty.setVisibility(TextView.GONE);
            rvHistory.setVisibility(RecyclerView.VISIBLE);

            HistoryAdapter adapter = new HistoryAdapter(this, historyCursor);
            rvHistory.setAdapter(adapter);
        }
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
        }
        return id;
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHistory();
    }
}