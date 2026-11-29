# Phần mềm Quản lý bán hàng - Java Swing + SQL Server

## Chức năng đã lập trình
- Form chính điều hướng đến 3 form: Sản phẩm, Khách hàng, Hóa đơn.
- Form Sản phẩm: tải danh sách, thêm, sửa, xóa, tìm kiếm theo mã/tên.
- Form Khách hàng: tải danh sách, thêm, sửa, xóa, tìm kiếm theo mã/tên/số điện thoại.
- Form Hóa đơn: lập hóa đơn gồm một mặt hàng, tìm kiếm hóa đơn và xem chi tiết.
- Dùng JDBC `PreparedStatement`, đóng kết nối bằng try-with-resources và transaction khi lập hóa đơn.

## 1. Chuẩn bị SQL Server
1. Mở SQL Server và chạy toàn bộ file `database/QLBanHang.sql`.
2. Mặc định chương trình kết nối `localhost:1433`, database `QLBanHang`, user `sa`.
3. Nếu khác cấu hình, thiết lập biến môi trường:
   - `QLBH_DB_URL` (ví dụ `jdbc:sqlserver://localhost:1433;databaseName=QLBanHang;encrypt=true;trustServerCertificate=true`)
   - `QLBH_DB_USER`
   - `QLBH_DB_PASSWORD`

Có thể sửa trực tiếp các giá trị mặc định trong `src/main/java/vn/edu/qlbh/config/DB.java`.
Bật TCP/IP và SQL Server Authentication nếu dùng tài khoản SQL; bảo đảm SQL Server đang chạy.

## 2. Chạy bằng IntelliJ IDEA / NetBeans
- Chọn Open Project và mở thư mục có `pom.xml`.
- Chờ Maven tải thư viện Microsoft SQL Server JDBC Driver.
- Chạy lớp `vn.edu.qlbh.Main`.
- Đăng nhập SQL Server không được cấu hình sẵn trong giao diện; ứng dụng dùng thông tin ở DB.java hoặc biến môi trường.

## 3. Dữ liệu mẫu
File SQL tạo các bảng `DanhMuc`, `SanPham`, `KhachHang`, `NhanVien`, `HoaDon`, `ChiTietHoaDon` và thêm dữ liệu mẫu.
Tài khoản nhân viên mẫu: `NV001`. Khách hàng mẫu: `KH001`. Danh mục mẫu: `DM001`.

## 4. Lưu ý
- Form Hóa đơn trong phiên bản mẫu lập hóa đơn một sản phẩm mỗi lần; có thể mở rộng thành giỏ hàng nhiều dòng.
- Không xóa sản phẩm đã xuất hiện trong chi tiết hóa đơn do ràng buộc khóa ngoại; ứng dụng sẽ hiển thị lỗi phù hợp.
- Đây là project mã nguồn chạy được sau khi cấu hình SQL Server, không phải file báo cáo Word.
