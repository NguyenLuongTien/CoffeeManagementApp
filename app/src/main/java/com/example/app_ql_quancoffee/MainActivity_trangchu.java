package com.example.app_ql_quancoffee;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity_trangchu extends AppCompatActivity {

    private Button btnManageProducts;
    private Button btnOrder;
    private Button btnCreateInvoice;
    private Button btnInvoiceHistory;
    private Button btnBaocaoTk;
    private Button btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_trangchu);

        initViews();
        setupListeners();
    }

    private void initViews() {
        btnManageProducts = findViewById(R.id.btnManageProducts);
        btnOrder = findViewById(R.id.btnOrder);
        btnCreateInvoice = findViewById(R.id.btnCreateInvoice);
        btnInvoiceHistory = findViewById(R.id.btnInvoiceHistory);
        btnBaocaoTk = findViewById(R.id.btnBaocaoTk);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void setupListeners() {
        btnManageProducts.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity_quanLySanPham.class));
        });

        btnOrder.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity_oder.class));
        });

        btnCreateInvoice.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity_taoHoaDon.class));
        });

        btnInvoiceHistory.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity_LichSuHoaDon.class));
        });

        btnBaocaoTk.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity_BaoCaoTk.class));
        });

        btnLogout.setOnClickListener(v -> {
            // Đăng xuất và quay về màn hình đăng nhập
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}