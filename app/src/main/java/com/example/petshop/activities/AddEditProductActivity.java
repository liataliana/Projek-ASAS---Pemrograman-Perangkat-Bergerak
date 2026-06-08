package com.example.petshop.activities;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.petshop.R;
import com.example.petshop.database.DatabaseHelper;

public class AddEditProductActivity extends AppCompatActivity {
    private EditText etName, etPrice, etDescription;
    private Spinner spCategory, spIcon;
    private Button btnSave, btnCancel;
    private DatabaseHelper dbHelper;
    private String mode;
    private int productId;
    private TextView tvTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_product);

        dbHelper = new DatabaseHelper(this);

        tvTitle = findViewById(R.id.tvTitle);
        etName = findViewById(R.id.etName);
        etPrice = findViewById(R.id.etPrice);
        spCategory = findViewById(R.id.spCategory);
        spIcon = findViewById(R.id.spIcon);
        etDescription = findViewById(R.id.etDescription);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        mode = getIntent().getStringExtra("mode");

        if (mode != null && mode.equals("edit")) {
            tvTitle.setText("Edit Produk");
            productId = getIntent().getIntExtra("product_id", -1);
            loadProductData();
        } else {
            tvTitle.setText("Tambah Produk Baru");
        }

        btnSave.setOnClickListener(v -> saveProduct());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void loadProductData() {
        Cursor cursor = dbHelper.getProductById(productId);
        if (cursor.moveToFirst()) {
            etName.setText(cursor.getString(cursor.getColumnIndexOrThrow("name")));
            etPrice.setText(String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow("price"))));

            // Set kategori
            String category = cursor.getString(cursor.getColumnIndexOrThrow("category"));
            String[] categories = getResources().getStringArray(R.array.category_array);
            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equals(category)) {
                    spCategory.setSelection(i);
                    break;
                }
            }

            // Set icon
            String icon = cursor.getString(cursor.getColumnIndexOrThrow("image"));
            String[] icons = getResources().getStringArray(R.array.icon_array);
            for (int i = 0; i < icons.length; i++) {
                if (getIconValue(icons[i]).equals(icon)) {
                    spIcon.setSelection(i);
                    break;
                }
            }

            etDescription.setText(cursor.getString(cursor.getColumnIndexOrThrow("description")));
        }
        cursor.close();
    }

    // Method getIconValue tetap sama, simpan string "dog", "cat", dll.
    private String getIconValue(String iconText) {
        if (iconText.contains("Dog")) return "dog";
        if (iconText.contains("Cat")) return "cat";
        if (iconText.contains("Bird")) return "bird";
        if (iconText.contains("Fish")) return "fish";
        if (iconText.contains("Rabbit")) return "rabbit";
        if (iconText.contains("Hamster")) return "hamster";
        if (iconText.contains("Turtle")) return "turtle";
        if (iconText.contains("Snake")) return "snake";
        if (iconText.contains("Frog")) return "frog";
        if (iconText.contains("Horse")) return "horse";
        if (iconText.contains("Parrot")) return "parrot";
        if (iconText.contains("Lizard")) return "lizard";
        if (iconText.contains("Mouse")) return "mouse";
        if (iconText.contains("Octopus")) return "octopus";
        if (iconText.contains("Bee")) return "bee";
        if (iconText.contains("Ladybug")) return "ladybug";
        if (iconText.contains("Butterfly")) return "butterfly";
        return "default_pet";
    }

    private void saveProduct() {
        String name = etName.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String category = spCategory.getSelectedItem().toString();
        String description = etDescription.getText().toString().trim();
        String iconValue = getIconValue(spIcon.getSelectedItem().toString());

        if (name.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Harap isi nama dan harga!", Toast.LENGTH_SHORT).show();
            return;
        }

        int price = Integer.parseInt(priceStr);

        boolean success;
        if (mode != null && mode.equals("add")) {
            long result = dbHelper.addProduct(name, price, category, description, iconValue);
            success = result != -1;
            if (success) {
                Toast.makeText(this, "Produk berhasil ditambahkan!", Toast.LENGTH_SHORT).show();
            }
        } else {
            int result = dbHelper.updateProduct(productId, name, price, category, description, iconValue);
            success = result > 0;
            if (success) {
                Toast.makeText(this, "Produk berhasil diupdate!", Toast.LENGTH_SHORT).show();
            }
        }

        if (success) {
            finish();
        } else {
            Toast.makeText(this, "Gagal menyimpan produk!", Toast.LENGTH_SHORT).show();
        }
    }
}