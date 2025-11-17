package com.example.app_ql_quancoffee;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity_taoHoaDon extends AppCompatActivity {

    private TextView textViewTableInfo;
    private TextView textViewDateTime;
    private ListView listViewInvoiceItems;
    private TextView textViewTotalAmount;
    private Button buttonConfirmPayment;
    private Button btnTrangchu3;


    private List<InvoiceItem> invoiceItems;
    private double totalAmount = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_tao_hoa_don);

        initViews();
        invoiceItems = new ArrayList<>();
        loadInvoiceData();
        setupListView();
        displayInvoiceInfo();
        setupListeners();
    }

    private void initViews() {
        textViewTableInfo = findViewById(R.id.textViewTableInfo);
        textViewDateTime = findViewById(R.id.textViewDateTime);
        listViewInvoiceItems = findViewById(R.id.listViewInvoiceItems);
        textViewTotalAmount = findViewById(R.id.textViewTotalAmount);
        buttonConfirmPayment = findViewById(R.id.buttonConfirmPayment);
        btnTrangchu3 = findViewById(R.id.btnTrangchu3);
    }

    private void loadInvoiceData() {
        // Nhận dữ liệu từ Intent
        String[] productNames = getIntent().getStringArrayExtra("productNames");
        double[] productPrices = getIntent().getDoubleArrayExtra("productPrices");
        int[] quantities = getIntent().getIntArrayExtra("quantities");

        if (productNames != null && productPrices != null && quantities != null) {
            for (int i = 0; i < productNames.length; i++) {
                InvoiceItem item = new InvoiceItem(
                        productNames[i],
                        quantities[i],
                        productPrices[i]
                );
                invoiceItems.add(item);
                totalAmount += item.getPrice() * item.getQuantity();
            }
        }
    }

    private void setupListView() {
        InvoiceItemAdapter adapter = new InvoiceItemAdapter(this, invoiceItems);
        listViewInvoiceItems.setAdapter(adapter);
    }

    private void displayInvoiceInfo() {
        // Hiển thị thông tin bàn
        textViewTableInfo.setText("Bàn: Bàn 5");

        // Hiển thị ngày giờ hiện tại
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        String currentDate = dateFormat.format(new Date());
        textViewDateTime.setText("Ngày: " + currentDate);

        // Hiển thị tổng tiền
        textViewTotalAmount.setText(formatPrice(totalAmount));
    }

    private void setupListeners() {
        buttonConfirmPayment.setOnClickListener(v -> confirmPayment());
        btnTrangchu3.setOnClickListener(v -> {
            finish(); // quay lại màn hình trước (trang chủ)
        });

    }

    private void confirmPayment() {
        // Lưu hóa đơn vào lịch sử
        saveInvoiceToHistory();

        Toast.makeText(this, "Thanh toán thành công!", Toast.LENGTH_SHORT).show();

        // Quay về trang chủ
        finish();
    }

    private void saveInvoiceToHistory() {
        SharedPreferences sharedPref = getSharedPreferences("InvoiceHistory", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();

        // Tạo ID hóa đơn
        String invoiceId = "HD" + System.currentTimeMillis();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        String currentDate = dateFormat.format(new Date());

        // Lưu hóa đơn dưới dạng string đơn giản
        StringBuilder invoiceData = new StringBuilder();
        invoiceData.append(invoiceId).append("|")
                .append(currentDate).append("|")
                .append(totalAmount).append("|");

        for (InvoiceItem item : invoiceItems) {
            invoiceData.append(item.getProductName()).append(",")
                    .append(item.getQuantity()).append(",")
                    .append(item.getPrice()).append(";");
        }

        // Lấy danh sách hóa đơn hiện tại
        String currentInvoices = sharedPref.getString("invoices", "");
        String newInvoices;
        if (currentInvoices.isEmpty()) {
            newInvoices = invoiceData.toString();
        } else {
            newInvoices = currentInvoices + "\n" + invoiceData.toString();
        }

        editor.putString("invoices", newInvoices);
        editor.apply();
    }

    private String formatPrice(double price) {
        return String.format(Locale.getDefault(), "%,.0f VND", price);
    }

    // Inner class InvoiceItem
    public static class InvoiceItem {
        private String productName;
        private int quantity;
        private double price;

        public InvoiceItem(String productName, int quantity, double price) {
            this.productName = productName;
            this.quantity = quantity;
            this.price = price;
        }

        public String getProductName() { return productName; }
        public int getQuantity() { return quantity; }
        public double getPrice() { return price; }
    }

    // Custom Adapter
    private class InvoiceItemAdapter extends ArrayAdapter<InvoiceItem> {

        public InvoiceItemAdapter(Context context, List<InvoiceItem> items) {
            super(context, 0, items);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(
                        android.R.layout.simple_list_item_2, parent, false
                );
            }

            InvoiceItem item = getItem(position);

            TextView text1 = convertView.findViewById(android.R.id.text1);
            TextView text2 = convertView.findViewById(android.R.id.text2);

            text1.setText(item.getProductName() + " x" + item.getQuantity());
            text2.setText(formatPrice(item.getPrice() * item.getQuantity()));

            return convertView;
        }
    }
}