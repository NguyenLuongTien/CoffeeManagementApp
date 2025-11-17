package com.example.app_ql_quancoffee;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class MainActivity_oder extends AppCompatActivity {

    private Spinner spinnerProducts;
    private Button buttonAddToCart;
    private ListView listViewCart;
    private Button buttonCheckout;
    private Button btnTrangchu4;

    private DatabaseHelper db;  // ✅ DatabaseHelper
    private List<Product> productList;  // ✅ Dùng Product class riêng
    private List<CartItem> cartList;
    private ArrayAdapter<String> productAdapter;
    private ArrayAdapter<String> cartAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_oder);

        db = new DatabaseHelper(this);
        initViews();
        productList = new ArrayList<>();
        cartList = new ArrayList<>();
        loadProducts();
        setupAdapters();
        setupListeners();
    }

    private void initViews() {
        spinnerProducts = findViewById(R.id.spinnerProducts);
        buttonAddToCart = findViewById(R.id.buttonAddToCart);
        listViewCart = findViewById(R.id.listViewCart);
        buttonCheckout = findViewById(R.id.buttonCheckout);
        btnTrangchu4 = findViewById(R.id.btnTrangchu4);
    }

    private void loadProducts() {
        // ✅ Load sản phẩm từ Database
        productList = db.getAllProducts();

        if (productList.isEmpty()) {
            Toast.makeText(this, "Chưa có sản phẩm. Vui lòng thêm sản phẩm trước!", Toast.LENGTH_LONG).show();
        }
    }

    private void setupAdapters() {
        // Adapter cho spinner sản phẩm
        List<String> productNames = new ArrayList<>();
        for (Product product : productList) {
            productNames.add(product.getName() + " - " + formatPrice(product.getPrice()));
        }
        productAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, productNames);
        productAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerProducts.setAdapter(productAdapter);

        // Adapter cho giỏ hàng
        cartAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>());
        listViewCart.setAdapter(cartAdapter);
    }

    private void setupListeners() {
        buttonAddToCart.setOnClickListener(v -> addToCart());

        listViewCart.setOnItemClickListener((parent, view, position, id) ->
                showCartItemOptions(position)
        );

        buttonCheckout.setOnClickListener(v -> checkout());

        if (btnTrangchu4 != null) {
            btnTrangchu4.setOnClickListener(v -> finish());
        }
    }

    private void addToCart() {
        if (productList.isEmpty()) {
            Toast.makeText(this, "Không có sản phẩm để thêm!", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedPosition = spinnerProducts.getSelectedItemPosition();
        if (selectedPosition >= 0 && selectedPosition < productList.size()) {
            Product selectedProduct = productList.get(selectedPosition);

            // Kiểm tra xem sản phẩm đã có trong giỏ chưa
            CartItem existingItem = null;
            for (CartItem item : cartList) {
                if (item.getProductId() == selectedProduct.getId()) {
                    existingItem = item;
                    break;
                }
            }

            if (existingItem != null) {
                existingItem.setQuantity(existingItem.getQuantity() + 1);
            } else {
                cartList.add(new CartItem(
                        selectedProduct.getId(),
                        selectedProduct.getName(),
                        selectedProduct.getPrice(),
                        1
                ));
            }

            updateCartView();
            Toast.makeText(this, "Đã thêm " + selectedProduct.getName() + " vào giỏ", Toast.LENGTH_SHORT).show();
        }
    }

    private void showCartItemOptions(int position) {
        CartItem cartItem = cartList.get(position);

        String[] options = {"Tăng số lượng", "Giảm số lượng", "Xóa"};

        new AlertDialog.Builder(this)
                .setTitle(cartItem.getProductName())
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0: // Tăng
                            cartItem.setQuantity(cartItem.getQuantity() + 1);
                            updateCartView();
                            break;
                        case 1: // Giảm
                            if (cartItem.getQuantity() > 1) {
                                cartItem.setQuantity(cartItem.getQuantity() - 1);
                                updateCartView();
                            } else {
                                Toast.makeText(this, "Số lượng tối thiểu là 1", Toast.LENGTH_SHORT).show();
                            }
                            break;
                        case 2: // Xóa
                            cartList.remove(position);
                            updateCartView();
                            Toast.makeText(this, "Đã xóa khỏi giỏ hàng", Toast.LENGTH_SHORT).show();
                            break;
                    }
                })
                .show();
    }

    private void updateCartView() {
        List<String> displayList = new ArrayList<>();
        for (CartItem item : cartList) {
            String line = item.getProductName() + " x" + item.getQuantity() +
                    " - " + formatPrice(item.getPrice() * item.getQuantity());
            displayList.add(line);
        }
        cartAdapter.clear();
        cartAdapter.addAll(displayList);
        cartAdapter.notifyDataSetChanged();
    }

    private void checkout() {
        if (cartList.isEmpty()) {
            Toast.makeText(this, "Giỏ hàng trống!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Chuyển dữ liệu giỏ hàng sang màn hình tạo hóa đơn
        Intent intent = new Intent(this, MainActivity_taoHoaDon.class);

        int[] productIds = new int[cartList.size()];
        String[] productNames = new String[cartList.size()];
        double[] productPrices = new double[cartList.size()];
        int[] quantities = new int[cartList.size()];

        for (int i = 0; i < cartList.size(); i++) {
            CartItem item = cartList.get(i);
            productIds[i] = item.getProductId();
            productNames[i] = item.getProductName();
            productPrices[i] = item.getPrice();
            quantities[i] = item.getQuantity();
        }

        intent.putExtra("productIds", productIds);
        intent.putExtra("productNames", productNames);
        intent.putExtra("productPrices", productPrices);
        intent.putExtra("quantities", quantities);

        startActivity(intent);

        // Clear giỏ hàng sau khi thanh toán
        cartList.clear();
        updateCartView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // ✅ Refresh danh sách sản phẩm khi quay lại
        loadProducts();
        setupAdapters();
    }

    private String formatPrice(double price) {
        return String.format("%,.0f VND", price);
    }

    // ✅ CartItem class
    public static class CartItem {
        private int productId;
        private String productName;
        private double price;
        private int quantity;

        public CartItem(int productId, String productName, double price, int quantity) {
            this.productId = productId;
            this.productName = productName;
            this.price = price;
            this.quantity = quantity;
        }

        public int getProductId() { return productId; }
        public String getProductName() { return productName; }
        public double getPrice() { return price; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
    }
}