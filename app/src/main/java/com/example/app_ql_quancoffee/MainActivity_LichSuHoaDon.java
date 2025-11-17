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

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity_LichSuHoaDon extends AppCompatActivity {

    private ListView listViewHistory;
    private List<InvoiceHistory> invoiceHistoryList;
    private InvoiceHistoryAdapter adapter;
    private Button btnTrangchu2;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_lich_su_hoa_don);

        initViews();
        invoiceHistoryList = new ArrayList<>();
        loadInvoiceHistory();
        setupListView();
        setupListeners();
    }

    private void initViews() {
        listViewHistory = findViewById(R.id.listViewHistory);
        btnTrangchu2 = findViewById(R.id.btnTrangchu2);
    }

    private void loadInvoiceHistory() {
        SharedPreferences sharedPref = getSharedPreferences("InvoiceHistory", Context.MODE_PRIVATE);
        String invoicesString = sharedPref.getString("invoices", "");

        if (invoicesString.isEmpty()) {
            Toast.makeText(this, "Chưa có hóa đơn nào", Toast.LENGTH_SHORT).show();
            return;
        }

        // Parse dữ liệu hóa đơn
        String[] invoices = invoicesString.split("\n");

        for (String invoiceData : invoices) {
            if (!invoiceData.isEmpty()) {
                String[] parts = invoiceData.split("\\|");
                if (parts.length >= 4) {
                    InvoiceHistory invoice = new InvoiceHistory(
                            parts[0],  // id
                            parts[1],  // date
                            parseDouble(parts[2]),  // totalAmount
                            parts[3]   // items
                    );
                    invoiceHistoryList.add(invoice);
                }
            }
        }
    }

    private double parseDouble(String value) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private void setupListView() {
        adapter = new InvoiceHistoryAdapter(this, invoiceHistoryList);
        listViewHistory.setAdapter(adapter);
    }

    private void setupListeners() {
        listViewHistory.setOnItemClickListener((parent, view, position, id) ->
                showInvoiceDetails(position)
        );
        btnTrangchu2.setOnClickListener(v -> {
            finish(); // quay lại màn hình trước (trang chủ)
        });

    }

    private void showInvoiceDetails(int position) {
        InvoiceHistory invoice = invoiceHistoryList.get(position);

        // Parse chi tiết các món
        StringBuilder itemsText = new StringBuilder();
        String[] items = invoice.getItems().split(";");

        for (String item : items) {
            if (!item.isEmpty()) {
                String[] itemParts = item.split(",");
                if (itemParts.length >= 3) {
                    String name = itemParts[0];
                    String quantity = itemParts[1];
                    double price = parseDouble(itemParts[2]);
                    int qty = Integer.parseInt(quantity);
                    itemsText.append("• ").append(name)
                            .append(" x").append(quantity)
                            .append(" - ").append(formatPrice(price * qty))
                            .append("\n");
                }
            }
        }

        new AlertDialog.Builder(this)
                .setTitle("Chi tiết hóa đơn " + invoice.getId())
                .setMessage("Ngày: " + invoice.getDate() + "\n\n" +
                        "Chi tiết:\n" + itemsText.toString() + "\n" +
                        "Tổng cộng: " + formatPrice(invoice.getTotalAmount()))
                .setPositiveButton("Đóng", null)
                .show();
    }

    private String formatPrice(double price) {
        return String.format(Locale.getDefault(), "%,.0f VND", price);
    }

    // Inner class InvoiceHistory
    public static class InvoiceHistory {
        private String id;
        private String date;
        private double totalAmount;
        private String items;

        public InvoiceHistory(String id, String date, double totalAmount, String items) {
            this.id = id;
            this.date = date;
            this.totalAmount = totalAmount;
            this.items = items;
        }

        public String getId() { return id; }
        public String getDate() { return date; }
        public double getTotalAmount() { return totalAmount; }
        public String getItems() { return items; }
    }

    // Custom Adapter
    private class InvoiceHistoryAdapter extends ArrayAdapter<InvoiceHistory> {

        public InvoiceHistoryAdapter(Context context, List<InvoiceHistory> invoices) {
            super(context, 0, invoices);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(
                        android.R.layout.simple_list_item_2, parent, false
                );
            }

            InvoiceHistory invoice = getItem(position);

            TextView text1 = convertView.findViewById(android.R.id.text1);
            TextView text2 = convertView.findViewById(android.R.id.text2);

            text1.setText(invoice.getId() + " - " + invoice.getDate());
            text2.setText(formatPrice(invoice.getTotalAmount()));

            return convertView;
        }
    }
}