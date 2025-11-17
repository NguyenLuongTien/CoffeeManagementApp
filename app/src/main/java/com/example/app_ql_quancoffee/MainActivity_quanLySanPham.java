package com.example.app_ql_quancoffee;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;
import com.example.app_ql_quancoffee.DatabaseHelper;
import com.example.app_ql_quancoffee.Product;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class MainActivity_quanLySanPham extends AppCompatActivity {

    private TextInputEditText editTextProductName;
    private TextInputEditText editTextProductPrice;
    private Button buttonAddProduct;
    private Button btnTrangchu5;
    private ListView listViewProducts;

    private List<Product> productList;
    private ArrayAdapter<String> adapter;

    private DatabaseHelper db;  // thêm database helper

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_quan_ly_san_pham);

        db = new DatabaseHelper(this);   // khởi tạo DB

        initViews();
        productList = new ArrayList<>();
        setupAdapter();
        setupListeners();
        loadProductsFromDatabase();
    }

    private void initViews() {
        editTextProductName = findViewById(R.id.editTextProductName);
        editTextProductPrice = findViewById(R.id.editTextProductPrice);
        buttonAddProduct = findViewById(R.id.buttonAddProduct);
        listViewProducts = findViewById(R.id.listViewProducts);
        btnTrangchu5 = findViewById(R.id.btnTrangchu5);
    }
    private void loadProducts() {
        productList = db.getAllProducts();
    }

    private void setupAdapter() {
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>());
        listViewProducts.setAdapter(adapter);
    }

    private void setupListeners() {

        buttonAddProduct.setOnClickListener(v -> addProduct());

        listViewProducts.setOnItemClickListener((parent, view, position, id) ->
                showProductOptions(position)
        );

        btnTrangchu5.setOnClickListener(v -> finish());
    }

    private void addProduct() {
        String name = editTextProductName.getText().toString().trim();
        String priceStr = editTextProductPrice.getText().toString().trim();

        if (name.isEmpty()) {
            editTextProductName.setError("Vui lòng nhập tên sản phẩm");
            return;
        }
        if (priceStr.isEmpty()) {
            editTextProductPrice.setError("Vui lòng nhập giá");
            return;
        }

        try {
            double price = Double.parseDouble(priceStr);

            long result = db.addProduct(name, price, "Không phân loại"); // thêm vào DB

            if (result != -1) {
                Toast.makeText(this, "Đã thêm sản phẩm!", Toast.LENGTH_SHORT).show();
                loadProductsFromDatabase();  // reload lại danh sách
            }

            editTextProductName.getText().clear();
            editTextProductPrice.getText().clear();

        } catch (Exception e) {
            editTextProductPrice.setError("Giá không hợp lệ");
        }
    }

    private void showProductOptions(int position) {
        Product product = productList.get(position);

        new AlertDialog.Builder(this)
                .setTitle(product.getName())
                .setMessage("Giá: " + formatPrice(product.getPrice()))
                .setPositiveButton("Sửa", (dialog, which) -> editProduct(position))
                .setNegativeButton("Xóa", (dialog, which) -> deleteProduct(position))
                .setNeutralButton("Đóng", null)
                .show();
    }

    private void editProduct(int position) {
        Product product = productList.get(position);

        editTextProductName.setText(product.getName());
        editTextProductPrice.setText(String.valueOf(product.getPrice()));

        // Xóa sản phẩm cũ khỏi DB trước
        db.deleteProduct(product.getId());

        Toast.makeText(this, "Hãy chỉnh sửa và nhấn Thêm để cập nhật!", Toast.LENGTH_LONG).show();
    }

    private void deleteProduct(int position) {
        Product product = productList.get(position);

        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn muốn xóa " + product.getName() + "?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    db.deleteProduct(product.getId());
                    loadProductsFromDatabase();
                    Toast.makeText(this, "Đã xóa sản phẩm", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void loadProductsFromDatabase() {
        productList = db.getAllProducts();   // lấy sản phẩm từ DB

        List<String> displayList = new ArrayList<>();
        for (Product product : productList) {
            displayList.add(product.getName() + " - " + formatPrice(product.getPrice()));
        }

        adapter.clear();
        adapter.addAll(displayList);
        adapter.notifyDataSetChanged();
    }

    private String formatPrice(double price) {
        return String.format("%,.0f VND", price);
    }
}
