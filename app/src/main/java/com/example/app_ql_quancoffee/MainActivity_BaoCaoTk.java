package com.example.app_ql_quancoffee;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainActivity_BaoCaoTk extends AppCompatActivity {

    private Spinner spinnerTimeFilter;
    private TextView textViewTotalRevenue;
    private TextView textViewTotalInvoices;
    private ListView listViewTopProducts;
    private Button btnTrangchu;

    private String[] timeFilters = {"Hôm nay", "Tuần này", "Tháng này", "Tất cả"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_bao_cao_tk);

        initViews();
        setupSpinner();
        setupListeners();
        calculateStatistics("Tất cả");
    }

    private void initViews() {
        spinnerTimeFilter = findViewById(R.id.spinnerTimeFilter);
        textViewTotalRevenue = findViewById(R.id.textViewTotalRevenue);
        textViewTotalInvoices = findViewById(R.id.textViewTotalInvoices);
        listViewTopProducts = findViewById(R.id.listViewTopProducts);
        btnTrangchu = findViewById(R.id.btnTrangchu);
    }

    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                timeFilters
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTimeFilter.setAdapter(adapter);

        // Mặc định chọn "Tất cả"
        spinnerTimeFilter.setSelection(3);
    }

    private void setupListeners() {
        spinnerTimeFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                calculateStatistics(timeFilters[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        btnTrangchu.setOnClickListener(v -> {
            finish(); // quay lại màn hình trước (trang chủ)
        });
    }

    private void calculateStatistics(String filter) {
        SharedPreferences sharedPref = getSharedPreferences("InvoiceHistory", Context.MODE_PRIVATE);
        String invoicesString = sharedPref.getString("invoices", "");

        if (invoicesString.isEmpty()) {
            textViewTotalRevenue.setText("0 VND");
            textViewTotalInvoices.setText("0");

            ArrayAdapter<String> emptyAdapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_list_item_1,
                    Collections.singletonList("Chưa có dữ liệu")
            );
            listViewTopProducts.setAdapter(emptyAdapter);
            return;
        }

        double totalRevenue = 0.0;
        int totalInvoices = 0;
        Map<String, ProductSales> productSales = new HashMap<>();

        String[] invoices = invoicesString.split("\n");
        Date currentDate = new Date();

        for (String invoiceData : invoices) {
            if (invoiceData.isEmpty()) continue;

            String[] parts = invoiceData.split("\\|");
            if (parts.length < 4) continue;

            String invoiceDate = parts[1];
            double amount = parseDouble(parts[2]);
            String items = parts[3];

            // Kiểm tra filter thời gian
            if (!isInTimeFilter(invoiceDate, filter, currentDate)) {
                continue;
            }

            totalRevenue += amount;
            totalInvoices++;

            // Phân tích sản phẩm
            String[] itemsList = items.split(";");
            for (String item : itemsList) {
                if (item.isEmpty()) continue;

                String[] itemParts = item.split(",");
                if (itemParts.length >= 3) {
                    String productName = itemParts[0];
                    int quantity = parseInt(itemParts[1]);
                    double price = parseDouble(itemParts[2]);

                    ProductSales sales = productSales.get(productName);
                    if (sales == null) {
                        sales = new ProductSales(productName, 0, 0.0);
                        productSales.put(productName, sales);
                    }
                    sales.quantity += quantity;
                    sales.revenue += (price * quantity);
                }
            }
        }

        // Hiển thị kết quả
        textViewTotalRevenue.setText(formatPrice(totalRevenue));
        textViewTotalInvoices.setText(String.valueOf(totalInvoices));

        // Sắp xếp sản phẩm theo doanh thu
        List<ProductSales> topProductsList = new ArrayList<>(productSales.values());
        Collections.sort(topProductsList, new Comparator<ProductSales>() {
            @Override
            public int compare(ProductSales p1, ProductSales p2) {
                return Double.compare(p2.revenue, p1.revenue);
            }
        });

        // Lấy top 5
        if (topProductsList.size() > 5) {
            topProductsList = topProductsList.subList(0, 5);
        }

        List<String> topProductsDisplay = new ArrayList<>();
        for (ProductSales product : topProductsList) {
            topProductsDisplay.add(product.name + "\nSố lượng: " + product.quantity +
                    " - Doanh thu: " + formatPrice(product.revenue));
        }

        ArrayAdapter<String> productsAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                topProductsDisplay.isEmpty() ?
                        Collections.singletonList("Chưa có dữ liệu") : topProductsDisplay
        );
        listViewTopProducts.setAdapter(productsAdapter);
    }

    private boolean isInTimeFilter(String invoiceDateStr, String filter, Date currentDate) {
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            Date invoiceDate = dateFormat.parse(invoiceDateStr);
            if (invoiceDate == null) return false;

            Calendar calendar = Calendar.getInstance();
            calendar.setTime(currentDate);

            switch (filter) {
                case "Hôm nay":
                    Calendar todayStart = Calendar.getInstance();
                    todayStart.set(Calendar.HOUR_OF_DAY, 0);
                    todayStart.set(Calendar.MINUTE, 0);
                    todayStart.set(Calendar.SECOND, 0);
                    return invoiceDate.after(todayStart.getTime());

                case "Tuần này":
                    calendar.set(Calendar.DAY_OF_WEEK, calendar.getFirstDayOfWeek());
                    calendar.set(Calendar.HOUR_OF_DAY, 0);
                    calendar.set(Calendar.MINUTE, 0);
                    calendar.set(Calendar.SECOND, 0);
                    return invoiceDate.after(calendar.getTime());

                case "Tháng này":
                    calendar.set(Calendar.DAY_OF_MONTH, 1);
                    calendar.set(Calendar.HOUR_OF_DAY, 0);
                    calendar.set(Calendar.MINUTE, 0);
                    calendar.set(Calendar.SECOND, 0);
                    return invoiceDate.after(calendar.getTime());

                default: // "Tất cả"
                    return true;
            }
        } catch (ParseException e) {
            return false;
        }
    }

    private double parseDouble(String value) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String formatPrice(double price) {
        return String.format(Locale.getDefault(), "%,.0f VND", price);
    }

    // Inner class ProductSales
    private static class ProductSales {
        String name;
        int quantity;
        double revenue;

        ProductSales(String name, int quantity, double revenue) {
            this.name = name;
            this.quantity = quantity;
            this.revenue = revenue;
        }
    }
}