package vn.edu.qlbh.ui;

import javax.swing.*;
import java.awt.*;

public class MainForm extends JFrame {
    public MainForm() {
        setTitle("PHẦN MỀM QUẢN LÝ BÁN HÀNG");
        setSize(760, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel title = new JLabel("QUẢN LÝ BÁN HÀNG", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        JLabel subtitle = new JLabel("Java Swing - SQL Server", SwingConstants.CENTER);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 15));

        JButton products = new JButton("Quản lý sản phẩm");
        JButton customers = new JButton("Quản lý khách hàng");
        JButton invoices = new JButton("Quản lý hóa đơn");
        JButton exit = new JButton("Thoát");
        for (JButton b : new JButton[]{products, customers, invoices, exit}) {
            b.setFont(new Font("Arial", Font.PLAIN, 17));
            b.setPreferredSize(new Dimension(230, 48));
        }
        products.addActionListener(e -> new ProductForm().setVisible(true));
        customers.addActionListener(e -> new CustomerForm().setVisible(true));
        invoices.addActionListener(e -> new InvoiceForm().setVisible(true));
        exit.addActionListener(e -> dispose());

        JPanel center = new JPanel(new GridLayout(4, 1, 12, 12));
        center.add(products); center.add(customers); center.add(invoices); center.add(exit);
        center.setBorder(BorderFactory.createEmptyBorder(25, 180, 35, 180));

        setLayout(new BorderLayout(10, 10));
        JPanel north = new JPanel(new GridLayout(2, 1, 4, 4));
        north.setBorder(BorderFactory.createEmptyBorder(25, 10, 0, 10));
        north.add(title); north.add(subtitle);
        add(north, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }
}
