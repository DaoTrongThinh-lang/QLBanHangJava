package vn.edu.qlbh.ui;

import vn.edu.qlbh.config.DB;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;

public class InvoiceForm extends JFrame {
    private final JTextField maHD=new JTextField(10), maKH=new JTextField(10), maNV=new JTextField("NV001",10);
    private final JTextField maSP=new JTextField(10), soLuong=new JTextField("1",6), giamGia=new JTextField("0",6);
    private final JTextField search=new JTextField(16);
    private final DefaultTableModel model=new DefaultTableModel(
        new String[]{"Mã HĐ","Ngày lập","Mã KH","Mã NV","Mã SP","Số lượng","Đơn giá","Giảm giá (%)"},0) {
        public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable table=new JTable(model);

    public InvoiceForm() {
        setTitle("QUẢN LÝ HÓA ĐƠN"); setSize(950,560); setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel form=new JPanel(new GridLayout(3,4,8,8));
        form.setBorder(BorderFactory.createTitledBorder("Thông tin lập hóa đơn"));
        addField(form,"Mã hóa đơn",maHD); addField(form,"Mã khách hàng (có thể trống)",maKH);
        addField(form,"Mã nhân viên",maNV); addField(form,"Mã sản phẩm",maSP);
        addField(form,"Số lượng",soLuong); addField(form,"Giảm giá (%)",giamGia);
        JButton create=new JButton("Lập hóa đơn");
        create.addActionListener(e->createInvoice());
        JButton find=new JButton("Tìm hóa đơn");
        find.addActionListener(e->load(search.getText().trim()));
        JButton all=new JButton("Tải lại");
        all.addActionListener(e->{search.setText("");load("");});
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(create); actions.add(new JLabel("Từ khóa:")); actions.add(search); actions.add(find); actions.add(all);
        JPanel north=new JPanel(new BorderLayout()); north.add(form,BorderLayout.CENTER); north.add(actions,BorderLayout.SOUTH);
        add(north,BorderLayout.NORTH); add(new JScrollPane(table),BorderLayout.CENTER);
        load("");
    }
    private void addField(JPanel p,String label,JTextField field){p.add(new JLabel(label));p.add(field);}

    private void createInvoice() {
        String id=maHD.getText().trim(), customer=maKH.getText().trim(), employee=maNV.getText().trim(), product=maSP.getText().trim();
        if(id.isEmpty()||employee.isEmpty()||product.isEmpty()){error("Mã hóa đơn, mã nhân viên và mã sản phẩm là bắt buộc.");return;}
        try {
            int qty=Integer.parseInt(soLuong.getText().trim());
            BigDecimal discount=new BigDecimal(giamGia.getText().trim());
            if(qty<=0||discount.compareTo(BigDecimal.ZERO)<0||discount.compareTo(new BigDecimal("100"))>0)
                throw new IllegalArgumentException("Số lượng phải > 0, giảm giá từ 0 đến 100.");
            try(Connection cn=DB.getConnection()) {
                cn.setAutoCommit(false);
                try {
                    BigDecimal price;
                    int stock;
                    try(PreparedStatement ps=cn.prepareStatement("SELECT DonGia,SoLuongTon FROM SanPham WHERE MaSP=?")) {
                        ps.setString(1,product);
                        try(ResultSet rs=ps.executeQuery()) {
                            if(!rs.next()) throw new SQLException("Không tìm thấy sản phẩm.");
                            price=rs.getBigDecimal("DonGia"); stock=rs.getInt("SoLuongTon");
                        }
                    }
                    if(stock<qty) throw new SQLException("Số lượng tồn không đủ.");
                    try(PreparedStatement ps=cn.prepareStatement("INSERT INTO HoaDon(MaHD,NgayLap,MaKH,MaNV) VALUES(?,SYSDATETIME(),NULLIF(?,''),?)")) {
                        ps.setString(1,id);ps.setString(2,customer);ps.setString(3,employee);ps.executeUpdate();
                    }
                    try(PreparedStatement ps=cn.prepareStatement("INSERT INTO ChiTietHoaDon(MaHD,MaSP,SoLuong,DonGiaBan,GiamGia) VALUES(?,?,?,?,?)")) {
                        ps.setString(1,id);ps.setString(2,product);ps.setInt(3,qty);ps.setBigDecimal(4,price);ps.setBigDecimal(5,discount);ps.executeUpdate();
                    }
                    try(PreparedStatement ps=cn.prepareStatement("UPDATE SanPham SET SoLuongTon=SoLuongTon-? WHERE MaSP=?")) {
                        ps.setInt(1,qty);ps.setString(2,product);ps.executeUpdate();
                    }
                    cn.commit();
                } catch(Exception ex) { cn.rollback(); throw ex; }
                finally { cn.setAutoCommit(true); }
            }
            JOptionPane.showMessageDialog(this,"Lập hóa đơn thành công.");
            maHD.setText("");maSP.setText("");soLuong.setText("1");giamGia.setText("0");load("");
        } catch(Exception ex){error(ex.getMessage());}
    }
    private void load(String keyword) {
        model.setRowCount(0);
        String sql="SELECT h.MaHD,h.NgayLap,h.MaKH,h.MaNV,ct.MaSP,ct.SoLuong,ct.DonGiaBan,ct.GiamGia " +
                   "FROM HoaDon h LEFT JOIN ChiTietHoaDon ct ON h.MaHD=ct.MaHD " +
                   "WHERE (?='' OR h.MaHD LIKE ? OR ISNULL(h.MaKH,'') LIKE ? OR h.MaNV LIKE ?) ORDER BY h.NgayLap DESC";
        try(Connection cn=DB.getConnection();PreparedStatement ps=cn.prepareStatement(sql)) {
            ps.setString(1,keyword);ps.setString(2,"%"+keyword+"%");ps.setString(3,"%"+keyword+"%");ps.setString(4,"%"+keyword+"%");
            try(ResultSet rs=ps.executeQuery()) {
                while(rs.next()) model.addRow(new Object[]{rs.getString(1),rs.getTimestamp(2),rs.getString(3),rs.getString(4),rs.getString(5),rs.getObject(6),rs.getBigDecimal(7),rs.getBigDecimal(8)});
            }
        } catch(SQLException ex){error(ex.getMessage());}
    }
    private void error(String msg){JOptionPane.showMessageDialog(this,msg,"Thông báo",JOptionPane.ERROR_MESSAGE);}
}
