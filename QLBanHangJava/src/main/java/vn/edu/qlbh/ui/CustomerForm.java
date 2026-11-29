package vn.edu.qlbh.ui;

public class CustomerForm extends CrudFrame {
    public CustomerForm() {
        super("QUẢN LÝ KHÁCH HÀNG", "KhachHang", "MaKH",
            new String[]{"MaKH","HoTen","SoDienThoai","Email","DiaChi"},
            new String[]{"Mã khách hàng","Họ tên","Số điện thoại","Email","Địa chỉ"});
    }
}
