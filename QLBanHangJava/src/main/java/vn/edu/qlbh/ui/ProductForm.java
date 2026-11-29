package vn.edu.qlbh.ui;

public class ProductForm extends CrudFrame {
    public ProductForm() {
        super("QUẢN LÝ SẢN PHẨM", "SanPham", "MaSP",
            new String[]{"MaSP","TenSP","MaDanhMuc","DonViTinh","DonGia","SoLuongTon"},
            new String[]{"Mã sản phẩm","Tên sản phẩm","Mã danh mục","Đơn vị tính","Đơn giá","Số lượng tồn"});
    }
}
