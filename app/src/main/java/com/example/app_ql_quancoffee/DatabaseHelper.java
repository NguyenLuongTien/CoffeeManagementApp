package com.example.app_ql_quancoffee;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database Info
    private static final String DATABASE_NAME = "QuanCoffeeDB";
    private static final int DATABASE_VERSION = 1;

    // Table Names
    private static final String TABLE_USERS = "users";
    private static final String TABLE_PRODUCTS = "products";
    private static final String TABLE_INVOICES = "invoices";
    private static final String TABLE_INVOICE_DETAILS = "invoice_details";

    // Users Table Columns
    private static final String USER_ID = "id";
    private static final String USER_USERNAME = "username";
    private static final String USER_PASSWORD = "password";
    private static final String USER_FULL_NAME = "full_name";
    private static final String USER_ROLE = "role";

    // Products Table Columns
    private static final String PRODUCT_ID = "id";
    private static final String PRODUCT_NAME = "name";
    private static final String PRODUCT_PRICE = "price";
    private static final String PRODUCT_CATEGORY = "category";
    private static final String PRODUCT_STATUS = "status"; // active/inactive

    // Invoices Table Columns
    private static final String INVOICE_ID = "id";
    private static final String INVOICE_CODE = "code";
    private static final String INVOICE_DATE = "date";
    private static final String INVOICE_TOTAL = "total_amount";
    private static final String INVOICE_USER_ID = "user_id";
    private static final String INVOICE_TABLE_NUMBER = "table_number";

    // Invoice Details Table Columns
    private static final String DETAIL_ID = "id";
    private static final String DETAIL_INVOICE_ID = "invoice_id";
    private static final String DETAIL_PRODUCT_ID = "product_id";
    private static final String DETAIL_PRODUCT_NAME = "product_name";
    private static final String DETAIL_QUANTITY = "quantity";
    private static final String DETAIL_PRICE = "price";
    private static final String DETAIL_SUBTOTAL = "subtotal";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Users Table
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + USER_USERNAME + " TEXT UNIQUE NOT NULL,"
                + USER_PASSWORD + " TEXT NOT NULL,"
                + USER_FULL_NAME + " TEXT,"
                + USER_ROLE + " TEXT DEFAULT 'staff'"
                + ")";
        db.execSQL(CREATE_USERS_TABLE);

        // Create Products Table
        String CREATE_PRODUCTS_TABLE = "CREATE TABLE " + TABLE_PRODUCTS + "("
                + PRODUCT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + PRODUCT_NAME + " TEXT NOT NULL,"
                + PRODUCT_PRICE + " REAL NOT NULL,"
                + PRODUCT_CATEGORY + " TEXT,"
                + PRODUCT_STATUS + " TEXT DEFAULT 'active'"
                + ")";
        db.execSQL(CREATE_PRODUCTS_TABLE);

        // Create Invoices Table
        String CREATE_INVOICES_TABLE = "CREATE TABLE " + TABLE_INVOICES + "("
                + INVOICE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + INVOICE_CODE + " TEXT UNIQUE NOT NULL,"
                + INVOICE_DATE + " TEXT NOT NULL,"
                + INVOICE_TOTAL + " REAL NOT NULL,"
                + INVOICE_USER_ID + " INTEGER,"
                + INVOICE_TABLE_NUMBER + " TEXT,"
                + "FOREIGN KEY(" + INVOICE_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + USER_ID + ")"
                + ")";
        db.execSQL(CREATE_INVOICES_TABLE);

        // Create Invoice Details Table
        String CREATE_DETAILS_TABLE = "CREATE TABLE " + TABLE_INVOICE_DETAILS + "("
                + DETAIL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + DETAIL_INVOICE_ID + " INTEGER NOT NULL,"
                + DETAIL_PRODUCT_ID + " INTEGER,"
                + DETAIL_PRODUCT_NAME + " TEXT NOT NULL,"
                + DETAIL_QUANTITY + " INTEGER NOT NULL,"
                + DETAIL_PRICE + " REAL NOT NULL,"
                + DETAIL_SUBTOTAL + " REAL NOT NULL,"
                + "FOREIGN KEY(" + DETAIL_INVOICE_ID + ") REFERENCES " + TABLE_INVOICES + "(" + INVOICE_ID + ")"
                + ")";
        db.execSQL(CREATE_DETAILS_TABLE);

        // Insert default admin user
        insertDefaultAdmin(db);

        // Insert sample products
        insertSampleProducts(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INVOICE_DETAILS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INVOICES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    private void insertDefaultAdmin(SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put(USER_USERNAME, "admin");
        values.put(USER_PASSWORD, "admin");
        values.put(USER_FULL_NAME, "Administrator");
        values.put(USER_ROLE, "admin");
        db.insert(TABLE_USERS, null, values);
    }

    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USERS + " WHERE "
                + USER_USERNAME + "=? AND " + USER_PASSWORD + "=?";
        Cursor cursor = db.rawQuery(query, new String[]{username, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // ==================== PRODUCT METHODS ====================

    private void insertSampleProducts(SQLiteDatabase db) {
        String[][] products = {
                {"Cà phê đen", "25000", "Cà phê"},
                {"Cà phê sữa", "30000", "Cà phê"},
                {"Trà sữa trân châu", "35000", "Trà sữa"},
                {"Sinh tố bơ", "40000", "Sinh tố"},
                {"Nước cam ép", "28000", "Nước ép"}
        };

        for (String[] product : products) {
            ContentValues values = new ContentValues();
            values.put(PRODUCT_NAME, product[0]);
            values.put(PRODUCT_PRICE, Double.parseDouble(product[1]));
            values.put(PRODUCT_CATEGORY, product[2]);
            values.put(PRODUCT_STATUS, "active");
            db.insert(TABLE_PRODUCTS, null, values);
        }
    }

    public long addProduct(String name, double price, String category) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(PRODUCT_NAME, name);
        values.put(PRODUCT_PRICE, price);
        values.put(PRODUCT_CATEGORY, category);
        values.put(PRODUCT_STATUS, "active");
        return db.insert(TABLE_PRODUCTS, null, values);
    }

    public int updateProduct(int id, String name, double price, String category) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(PRODUCT_NAME, name);
        values.put(PRODUCT_PRICE, price);
        values.put(PRODUCT_CATEGORY, category);
        return db.update(TABLE_PRODUCTS, values, PRODUCT_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    public int deleteProduct(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_PRODUCTS, PRODUCT_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    //Trả về List<Product> thay vì List<DatabaseHelper.Product>
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        String query = "SELECT * FROM " + TABLE_PRODUCTS + " WHERE " + PRODUCT_STATUS + "='active'";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                Product product = new Product(
                        cursor.getInt(cursor.getColumnIndexOrThrow(PRODUCT_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(PRODUCT_NAME)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(PRODUCT_PRICE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(PRODUCT_CATEGORY))
                );
                products.add(product);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return products;
    }

    //  Trả về Product thay vì DatabaseHelper.Product
    public Product getProductById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PRODUCTS, null, PRODUCT_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);

        Product product = null;
        if (cursor.moveToFirst()) {
            product = new Product(
                    cursor.getInt(cursor.getColumnIndexOrThrow(PRODUCT_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(PRODUCT_NAME)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(PRODUCT_PRICE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(PRODUCT_CATEGORY))
            );
        }
        cursor.close();
        return product;
    }

    // ==================== INVOICE METHODS ====================

    public long addInvoice(String code, double totalAmount, int userId, String tableNumber,
                           List<InvoiceDetail> details) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        long invoiceId = -1;

        try {
            // Insert invoice
            ContentValues invoiceValues = new ContentValues();
            invoiceValues.put(INVOICE_CODE, code);
            invoiceValues.put(INVOICE_DATE, getCurrentDateTime());
            invoiceValues.put(INVOICE_TOTAL, totalAmount);
            invoiceValues.put(INVOICE_USER_ID, userId);
            invoiceValues.put(INVOICE_TABLE_NUMBER, tableNumber);
            invoiceId = db.insert(TABLE_INVOICES, null, invoiceValues);

            // Insert invoice details
            if (invoiceId != -1) {
                for (InvoiceDetail detail : details) {
                    ContentValues detailValues = new ContentValues();
                    detailValues.put(DETAIL_INVOICE_ID, invoiceId);
                    detailValues.put(DETAIL_PRODUCT_ID, detail.getProductId());
                    detailValues.put(DETAIL_PRODUCT_NAME, detail.getProductName());
                    detailValues.put(DETAIL_QUANTITY, detail.getQuantity());
                    detailValues.put(DETAIL_PRICE, detail.getPrice());
                    detailValues.put(DETAIL_SUBTOTAL, detail.getSubtotal());
                    db.insert(TABLE_INVOICE_DETAILS, null, detailValues);
                }
            }

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }

        return invoiceId;
    }

    public List<Invoice> getAllInvoices() {
        List<Invoice> invoices = new ArrayList<>();
        String query = "SELECT * FROM " + TABLE_INVOICES + " ORDER BY " + INVOICE_DATE + " DESC";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                Invoice invoice = new Invoice(
                        cursor.getInt(cursor.getColumnIndexOrThrow(INVOICE_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(INVOICE_CODE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(INVOICE_DATE)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(INVOICE_TOTAL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(INVOICE_TABLE_NUMBER))
                );
                invoices.add(invoice);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return invoices;
    }

    public List<InvoiceDetail> getInvoiceDetails(int invoiceId) {
        List<InvoiceDetail> details = new ArrayList<>();
        String query = "SELECT * FROM " + TABLE_INVOICE_DETAILS + " WHERE " + DETAIL_INVOICE_ID + "=?";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(invoiceId)});

        if (cursor.moveToFirst()) {
            do {
                InvoiceDetail detail = new InvoiceDetail(
                        cursor.getInt(cursor.getColumnIndexOrThrow(DETAIL_PRODUCT_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DETAIL_PRODUCT_NAME)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(DETAIL_QUANTITY)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(DETAIL_PRICE))
                );
                details.add(detail);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return details;
    }

    // ==================== STATISTICS METHODS ====================

    public double getTotalRevenue(String startDate, String endDate) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT SUM(" + INVOICE_TOTAL + ") as total FROM " + TABLE_INVOICES;

        if (startDate != null && endDate != null) {
            query += " WHERE " + INVOICE_DATE + " BETWEEN ? AND ?";
        }

        Cursor cursor = startDate != null && endDate != null ?
                db.rawQuery(query, new String[]{startDate, endDate}) :
                db.rawQuery(query, null);

        double total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    public int getTotalInvoiceCount(String startDate, String endDate) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_INVOICES;

        if (startDate != null && endDate != null) {
            query += " WHERE " + INVOICE_DATE + " BETWEEN ? AND ?";
        }

        Cursor cursor = startDate != null && endDate != null ?
                db.rawQuery(query, new String[]{startDate, endDate}) :
                db.rawQuery(query, null);

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public List<ProductSales> getTopSellingProducts(int limit) {
        List<ProductSales> topProducts = new ArrayList<>();
        String query = "SELECT " + DETAIL_PRODUCT_NAME + ", " +
                "SUM(" + DETAIL_QUANTITY + ") as total_quantity, " +
                "SUM(" + DETAIL_SUBTOTAL + ") as total_revenue " +
                "FROM " + TABLE_INVOICE_DETAILS + " " +
                "GROUP BY " + DETAIL_PRODUCT_NAME + " " +
                "ORDER BY total_revenue DESC " +
                "LIMIT ?";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(limit)});

        if (cursor.moveToFirst()) {
            do {
                ProductSales sales = new ProductSales(
                        cursor.getString(0),
                        cursor.getInt(1),
                        cursor.getDouble(2)
                );
                topProducts.add(sales);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return topProducts;
    }

    // ==================== HELPER METHODS ====================

    private String getCurrentDateTime() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return dateFormat.format(new Date());
    }

    public String generateInvoiceCode() {
        return "HD" + System.currentTimeMillis();
    }

    // REMOVED: DatabaseHelper.Product - Dùng Product class riêng

    public static class Invoice {
        private int id;
        private String code;
        private String date;
        private double totalAmount;
        private String tableNumber;

        public Invoice(int id, String code, String date, double totalAmount, String tableNumber) {
            this.id = id;
            this.code = code;
            this.date = date;
            this.totalAmount = totalAmount;
            this.tableNumber = tableNumber;
        }

        public int getId() { return id; }
        public String getCode() { return code; }
        public String getDate() { return date; }
        public double getTotalAmount() { return totalAmount; }
        public String getTableNumber() { return tableNumber; }
    }

    public static class InvoiceDetail {
        private int productId;
        private String productName;
        private int quantity;
        private double price;

        public InvoiceDetail(int productId, String productName, int quantity, double price) {
            this.productId = productId;
            this.productName = productName;
            this.quantity = quantity;
            this.price = price;
        }

        public int getProductId() { return productId; }
        public String getProductName() { return productName; }
        public int getQuantity() { return quantity; }
        public double getPrice() { return price; }
        public double getSubtotal() { return quantity * price; }
    }

    public static class ProductSales {
        private String name;
        private int quantity;
        private double revenue;

        public ProductSales(String name, int quantity, double revenue) {
            this.name = name;
            this.quantity = quantity;
            this.revenue = revenue;
        }

        public String getName() { return name; }
        public int getQuantity() { return quantity; }
        public double getRevenue() { return revenue; }
    }
}