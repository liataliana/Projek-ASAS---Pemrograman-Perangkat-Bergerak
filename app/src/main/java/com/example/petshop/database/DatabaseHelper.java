package com.example.petshop.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "petshop.db";
    private static final int DATABASE_VERSION = 3;

    // Users table
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_ROLE = "role";

    // Products table
    public static final String TABLE_PRODUCTS = "products";
    public static final String COLUMN_PRODUCT_ID = "id";
    public static final String COLUMN_PRODUCT_NAME = "name";
    public static final String COLUMN_PRODUCT_PRICE = "price";
    public static final String COLUMN_PRODUCT_CATEGORY = "category";
    public static final String COLUMN_PRODUCT_DESC = "description";
    public static final String COLUMN_PRODUCT_IMAGE = "image";

    // Cart table
    public static final String TABLE_CART = "cart";
    public static final String COLUMN_CART_ID = "id";
    public static final String COLUMN_CART_USER_ID = "user_id";
    public static final String COLUMN_CART_PRODUCT_ID = "product_id";
    public static final String COLUMN_CART_PRODUCT_NAME = "product_name";
    public static final String COLUMN_CART_PRICE = "price";
    public static final String COLUMN_CART_QUANTITY = "quantity";

    // Transactions table
    public static final String TABLE_TRANSACTIONS = "transactions";
    public static final String COLUMN_TRANS_ID = "id";
    public static final String COLUMN_TRANS_USER_ID = "user_id";
    public static final String COLUMN_TRANS_USER_NAME = "user_name";
    public static final String COLUMN_TRANS_TOTAL = "total_amount";
    public static final String COLUMN_TRANS_DATE = "date";

    // Transaction Details table
    public static final String TABLE_TRANS_DETAILS = "transaction_details";
    public static final String COLUMN_DETAIL_ID = "id";
    public static final String COLUMN_DETAIL_TRANS_ID = "transaction_id";
    public static final String COLUMN_DETAIL_PRODUCT_NAME = "product_name";
    public static final String COLUMN_DETAIL_PRICE = "price";
    public static final String COLUMN_DETAIL_QUANTITY = "quantity";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Users table
        String createUsers = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USERNAME + " TEXT UNIQUE,"
                + COLUMN_PASSWORD + " TEXT,"
                + COLUMN_ROLE + " TEXT)";
        db.execSQL(createUsers);

        // Products table
        String createProducts = "CREATE TABLE " + TABLE_PRODUCTS + "("
                + COLUMN_PRODUCT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_PRODUCT_NAME + " TEXT,"
                + COLUMN_PRODUCT_PRICE + " INTEGER,"
                + COLUMN_PRODUCT_CATEGORY + " TEXT,"
                + COLUMN_PRODUCT_DESC + " TEXT,"
                + COLUMN_PRODUCT_IMAGE + " TEXT)";
        db.execSQL(createProducts);

        // Cart table
        String createCart = "CREATE TABLE " + TABLE_CART + "("
                + COLUMN_CART_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_CART_USER_ID + " INTEGER,"
                + COLUMN_CART_PRODUCT_ID + " INTEGER,"
                + COLUMN_CART_PRODUCT_NAME + " TEXT,"
                + COLUMN_CART_PRICE + " INTEGER,"
                + COLUMN_CART_QUANTITY + " INTEGER)";
        db.execSQL(createCart);

        // Transactions table
        String createTransactions = "CREATE TABLE " + TABLE_TRANSACTIONS + "("
                + COLUMN_TRANS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_TRANS_USER_ID + " INTEGER,"
                + COLUMN_TRANS_USER_NAME + " TEXT,"
                + COLUMN_TRANS_TOTAL + " INTEGER,"
                + COLUMN_TRANS_DATE + " TEXT)";
        db.execSQL(createTransactions);

        // Transaction Details table
        String createTransDetails = "CREATE TABLE " + TABLE_TRANS_DETAILS + "("
                + COLUMN_DETAIL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_DETAIL_TRANS_ID + " INTEGER,"
                + COLUMN_DETAIL_PRODUCT_NAME + " TEXT,"
                + COLUMN_DETAIL_PRICE + " INTEGER,"
                + COLUMN_DETAIL_QUANTITY + " INTEGER)";
        db.execSQL(createTransDetails);

        // Insert default admin
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, "admin");
        values.put(COLUMN_PASSWORD, "admin123");
        values.put(COLUMN_ROLE, "admin");
        db.insert(TABLE_USERS, null, values);

        // Insert sample products
        insertSampleProducts(db);
    }

    private void insertSampleProducts(SQLiteDatabase db) {
        String[][] products = {
                {"Whiskas Cat Food", "45000", "Makanan", "Makanan kucing premium", "cat"},
                {"Royal Canin Dog Food", "120000", "Makanan", "Makanan anjing dewasa", "dog"},
                {"Cat Litter", "35000", "Kesehatan", "Pasir kucing wangi melati", "cat"},
                {"Dog Harness", "75000", "Aksesoris", "Harness anjing ukuran M", "dog"},
                {"Bird Cage", "250000", "Kandang", "Kandang burung ukuran sedang", "bird"},
                {"Chew Toy", "25000", "Mainan", "Mainan kunyah untuk anjing", "dog"},
                {"Vitamin Kucing", "50000", "Kesehatan", "Vitamin untuk daya tahan tubuh", "cat"},
                {"Grooming Brush", "30000", "Aksesoris", "Sikat grooming 2 in 1", "dog"}
        };

        for (String[] product : products) {
            ContentValues values = new ContentValues();
            values.put(COLUMN_PRODUCT_NAME, product[0]);
            values.put(COLUMN_PRODUCT_PRICE, Integer.parseInt(product[1]));
            values.put(COLUMN_PRODUCT_CATEGORY, product[2]);
            values.put(COLUMN_PRODUCT_DESC, product[3]);
            values.put(COLUMN_PRODUCT_IMAGE, product[4]);
            db.insert(TABLE_PRODUCTS, null, values);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CART);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANS_DETAILS);
        onCreate(db);
    }

    // ============ USER OPERATIONS ============
    public boolean registerUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_PASSWORD, password);
        values.put(COLUMN_ROLE, "user");

        long result = db.insert(TABLE_USERS, null, values);
        db.close();
        return result != -1;
    }

    public String loginUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String role = null;
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT " + COLUMN_ROLE + " FROM " + TABLE_USERS +
                            " WHERE " + COLUMN_USERNAME + "=? AND " + COLUMN_PASSWORD + "=?",
                    new String[]{username, password});
            if (cursor.moveToFirst()) {
                role = cursor.getString(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return role;
    }

    public boolean isUsernameExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        boolean exists = false;
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT 1 FROM " + TABLE_USERS + " WHERE " + COLUMN_USERNAME + "=?",
                    new String[]{username});
            exists = cursor.getCount() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return exists;
    }

    // ============ PRODUCT OPERATIONS ============
    public long addProduct(String name, int price, String category, String desc, String image) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PRODUCT_NAME, name);
        values.put(COLUMN_PRODUCT_PRICE, price);
        values.put(COLUMN_PRODUCT_CATEGORY, category);
        values.put(COLUMN_PRODUCT_DESC, desc);
        values.put(COLUMN_PRODUCT_IMAGE, image);
        long result = db.insert(TABLE_PRODUCTS, null, values);
        db.close();
        return result;
    }

    public int updateProduct(int id, String name, int price, String category, String desc, String image) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PRODUCT_NAME, name);
        values.put(COLUMN_PRODUCT_PRICE, price);
        values.put(COLUMN_PRODUCT_CATEGORY, category);
        values.put(COLUMN_PRODUCT_DESC, desc);
        values.put(COLUMN_PRODUCT_IMAGE, image);
        int result = db.update(TABLE_PRODUCTS, values, COLUMN_PRODUCT_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result;
    }

    public void deleteProduct(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_PRODUCTS, COLUMN_PRODUCT_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public Cursor getAllProducts() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_PRODUCTS, null);
    }

    public Cursor searchProducts(String keyword) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_PRODUCTS + " WHERE " + COLUMN_PRODUCT_NAME + " LIKE ?",
                new String[]{"%" + keyword + "%"});
    }

    public Cursor getProductById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_PRODUCTS + " WHERE " + COLUMN_PRODUCT_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    // ============ CART OPERATIONS ============
    public void addToCart(int userId, int productId, String productName, int price) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT * FROM " + TABLE_CART + " WHERE " + COLUMN_CART_USER_ID + "=? AND " + COLUMN_CART_PRODUCT_ID + "=?",
                    new String[]{String.valueOf(userId), String.valueOf(productId)});

            if (cursor.moveToFirst()) {
                int currentQty = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CART_QUANTITY));
                int newQty = currentQty + 1;
                ContentValues values = new ContentValues();
                values.put(COLUMN_CART_QUANTITY, newQty);
                db.update(TABLE_CART, values, COLUMN_CART_USER_ID + "=? AND " + COLUMN_CART_PRODUCT_ID + "=?",
                        new String[]{String.valueOf(userId), String.valueOf(productId)});
            } else {
                ContentValues values = new ContentValues();
                values.put(COLUMN_CART_USER_ID, userId);
                values.put(COLUMN_CART_PRODUCT_ID, productId);
                values.put(COLUMN_CART_PRODUCT_NAME, productName);
                values.put(COLUMN_CART_PRICE, price);
                values.put(COLUMN_CART_QUANTITY, 1);
                db.insert(TABLE_CART, null, values);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
    }

    public Cursor getCart(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_CART + " WHERE " + COLUMN_CART_USER_ID + "=?",
                new String[]{String.valueOf(userId)});
    }

    public void updateCartQuantity(int cartId, int newQuantity) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CART_QUANTITY, newQuantity);
        db.update(TABLE_CART, values, COLUMN_CART_ID + "=?", new String[]{String.valueOf(cartId)});
        db.close();
    }

    public void removeFromCart(int cartId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_CART, COLUMN_CART_ID + "=?", new String[]{String.valueOf(cartId)});
        db.close();
    }

    public void clearCart(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_CART, COLUMN_CART_USER_ID + "=?", new String[]{String.valueOf(userId)});
        db.close();
    }

    // ============ TRANSACTION OPERATIONS ============
    public boolean checkout(int userId, String userName, int totalAmount) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        boolean success = false;

        try {
            // Insert into transactions
            ContentValues transValues = new ContentValues();
            transValues.put(COLUMN_TRANS_USER_ID, userId);
            transValues.put(COLUMN_TRANS_USER_NAME, userName);
            transValues.put(COLUMN_TRANS_TOTAL, totalAmount);
            transValues.put(COLUMN_TRANS_DATE, new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));
            long transId = db.insert(TABLE_TRANSACTIONS, null, transValues);

            if (transId == -1) return false;

            // Insert cart items into transaction_details
            Cursor cartCursor = null;
            try {
                cartCursor = db.rawQuery("SELECT * FROM " + TABLE_CART + " WHERE " + COLUMN_CART_USER_ID + "=?",
                        new String[]{String.valueOf(userId)});

                while (cartCursor.moveToNext()) {
                    ContentValues detailValues = new ContentValues();
                    detailValues.put(COLUMN_DETAIL_TRANS_ID, transId);
                    detailValues.put(COLUMN_DETAIL_PRODUCT_NAME, cartCursor.getString(cartCursor.getColumnIndexOrThrow(COLUMN_CART_PRODUCT_NAME)));
                    detailValues.put(COLUMN_DETAIL_PRICE, cartCursor.getInt(cartCursor.getColumnIndexOrThrow(COLUMN_CART_PRICE)));
                    detailValues.put(COLUMN_DETAIL_QUANTITY, cartCursor.getInt(cartCursor.getColumnIndexOrThrow(COLUMN_CART_QUANTITY)));
                    db.insert(TABLE_TRANS_DETAILS, null, detailValues);
                }
            } finally {
                if (cartCursor != null) cartCursor.close();
            }

            // Clear cart
            db.delete(TABLE_CART, COLUMN_CART_USER_ID + "=?", new String[]{String.valueOf(userId)});

            db.setTransactionSuccessful();
            success = true;
        } catch (Exception e) {
            e.printStackTrace();
            success = false;
        } finally {
            db.endTransaction();
            db.close();
        }
        return success;
    }

    public Cursor getUserTransactions(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_TRANSACTIONS + " WHERE " + COLUMN_TRANS_USER_ID + "=? ORDER BY " + COLUMN_TRANS_ID + " DESC",
                new String[]{String.valueOf(userId)});
    }

    public int getTotalSpent(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        int total = 0;
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT SUM(" + COLUMN_TRANS_TOTAL + ") FROM " + TABLE_TRANSACTIONS + " WHERE " + COLUMN_TRANS_USER_ID + "=?",
                    new String[]{String.valueOf(userId)});
            if (cursor.moveToFirst()) {
                total = cursor.getInt(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
            // JANGAN tutup db di sini!
        }
        return total;
    }

    public Cursor getTransactionDetails(int transactionId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_TRANS_DETAILS + " WHERE " + COLUMN_DETAIL_TRANS_ID + "=?",
                new String[]{String.valueOf(transactionId)});
    }
}