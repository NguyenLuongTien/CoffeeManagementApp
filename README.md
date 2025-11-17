# ☕ Coffee Management App

Ứng dụng quản lý quán cà phê trên Android

## 📱 Tính năng

- 🔐 **Đăng nhập hệ thống**
- 📦 **Quản lý sản phẩm** - Thêm, sửa, xóa sản phẩm
- 🛒 **Tạo đơn hàng** - Chọn sản phẩm và thêm vào giỏ hàng
- 💰 **Thanh toán** - Tạo và in hóa đơn
- 📊 **Lịch sử hóa đơn** - Xem chi tiết các đơn đã thanh toán
- 📈 **Báo cáo thống kê** - Doanh thu, số lượng hóa đơn, top sản phẩm bán chạy

## 🛠️ Công nghệ sử dụng

- **Ngôn ngữ**: Java
- **Platform**: Android SDK (API 21+)
- **Database**: SQLite
- **UI**: Material Design Components
- **Architecture**: MVC Pattern

## 📸 Screenshots

_(Thêm ảnh màn hình ứng dụng)_

## 🚀 Cài đặt và chạy

### Yêu cầu:
- Android Studio Arctic Fox trở lên
- JDK 11+
- Android SDK API 21+

### Các bước:
1. Clone repository này
```bash
git clone https://github.com/NguyenLuongTien/CoffeeManagementApp.git
```

2. Mở project bằng Android Studio

3. Sync Gradle và build project

4. Chạy trên emulator hoặc thiết bị thật

## 👤 Tài khoản mặc định

- **Username**: `admin`
- **Password**: `admin`

## 📂 Cấu trúc project
```
app/
├── src/main/
│   ├── java/com/example/app_ql_quancoffee/
│   │   ├── MainActivity.java              # Màn hình đăng nhập
│   │   ├── MainActivity_trangchu.java     # Trang chủ
│   │   ├── MainActivity_quanLySanPham.java # Quản lý sản phẩm
│   │   ├── MainActivity_oder.java         # Tạo đơn hàng
│   │   ├── MainActivity_taoHoaDon.java    # Thanh toán
│   │   ├── MainActivity_LichSuHoaDon.java # Lịch sử
│   │   ├── MainActivity_BaoCaoTk.java     # Báo cáo
│   │   ├── DatabaseHelper.java            # SQLite Helper
│   │   └── Product.java                   # Model
│   └── res/
│       └── layout/                        # XML layouts
```

## 📊 Database Schema

### Bảng `users`
- id, username, password, full_name, role

### Bảng `products`
- id, name, price, category, status

### Bảng `invoices`
- id, code, date, total_amount, user_id, table_number

### Bảng `invoice_details`
- id, invoice_id, product_id, product_name, quantity, price, subtotal

## 🔄 Tính năng sắp tới

- [ ] Thêm tính năng đặt bàn
- [ ] Quản lý nhân viên
- [ ] Xuất báo cáo Excel
- [ ] Tích hợp thanh toán online
- [ ] Dark mode

## 👨‍💻 Tác giả

**Nguyễn Lương Tiến**
- GitHub: [@NguyenLuongTien](https://github.com/NguyenLuongTien)

## 📝 License

MIT License - Xem file [LICENSE](LICENSE) để biết thêm chi tiết.

## 🤝 Đóng góp

Mọi đóng góp đều được chào đón! Vui lòng tạo Issue hoặc Pull Request.

---

⭐ **Nếu thấy project hữu ích, hãy cho 1 star nhé!** ⭐
