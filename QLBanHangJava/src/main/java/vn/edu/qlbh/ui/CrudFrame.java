package vn.edu.qlbh.ui;

import vn.edu.qlbh.config.DB;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.*;

abstract class CrudFrame extends JFrame {
    protected final String table;
    protected final String[] columns;
    protected final String[] labels;
    protected final JTextField[] fields;
    protected final JTextField searchField = new JTextField(18);
    protected final JTable grid = new JTable();
    protected final DefaultTableModel model;
    protected final String keyColumn;

    CrudFrame(String title, String table, String keyColumn, String[] columns, String[] labels) {
        super(title);
        this.table = table; this.keyColumn = keyColumn;
        this.columns = columns; this.labels = labels;
        this.fields = new JTextField[columns.length];
        this.model = new DefaultTableModel(labels, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        setSize(980, 620); setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        buildUI();
        loadData("");
    }

    private void buildUI() {
        JPanel input = new JPanel(new GridLayout(columns.length, 2, 8, 6));
        input.setBorder(BorderFactory.createTitledBorder("Thông tin"));
        for (int i=0; i<columns.length; i++) {
            input.add(new JLabel(labels[i]));
            fields[i] = new JTextField();
            input.add(fields[i]);
        }
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Thêm"), update = new JButton("Sửa"),
                delete = new JButton("Xóa"), clear = new JButton("Làm mới");
        add.addActionListener(e -> insertRecord());
        update.addActionListener(e -> updateRecord());
        delete.addActionListener(e -> deleteRecord());
        clear.addActionListener(e -> clearFields());
        buttons.add(add); buttons.add(update); buttons.add(delete); buttons.add(clear);

        JButton search = new JButton("Tìm kiếm");
        search.addActionListener(e -> loadData(searchField.getText().trim()));
        JButton refresh = new JButton("Tải lại");
        refresh.addActionListener(e -> { searchField.setText(""); loadData(""); });
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Từ khóa:")); searchPanel.add(searchField);
        searchPanel.add(search); searchPanel.add(refresh);

        grid.setModel(model);
        grid.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        grid.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && grid.getSelectedRow() >= 0) {
                int r = grid.convertRowIndexToModel(grid.getSelectedRow());
                for (int i=0; i<fields.length; i++) fields[i].setText(
                    Objects.toString(model.getValueAt(r, i), ""));
            }
        });
        JPanel top = new JPanel(new BorderLayout(8,8));
        top.add(input, BorderLayout.CENTER); top.add(buttons, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(grid), BorderLayout.CENTER);
        add(searchPanel, BorderLayout.SOUTH);
    }

    protected void loadData(String keyword) {
        model.setRowCount(0);
        StringBuilder sql = new StringBuilder("SELECT ");
        sql.append(String.join(",", columns)).append(" FROM ").append(table);
        if (!keyword.isBlank()) {
            sql.append(" WHERE ");
            for (int i=0; i<columns.length; i++) {
                if (i>0) sql.append(" OR ");
                sql.append(columns[i]).append(" LIKE ?");
            }
        }
        try (Connection cn=DB.getConnection(); PreparedStatement ps=cn.prepareStatement(sql.toString())) {
            if (!keyword.isBlank()) for (int i=1; i<=columns.length; i++) ps.setString(i, "%"+keyword+"%");
            try (ResultSet rs=ps.executeQuery()) {
                while (rs.next()) {
                    Object[] row=new Object[columns.length];
                    for (int i=0; i<columns.length; i++) row[i]=rs.getObject(i+1);
                    model.addRow(row);
                }
            }
        } catch (SQLException ex) { showError(ex); }
    }

    private void insertRecord() {
        try {
            validateFields();
            String marks=String.join(",", Collections.nCopies(columns.length, "?"));
            String sql="INSERT INTO "+table+"("+String.join(",",columns)+") VALUES("+marks+")";
            try (Connection cn=DB.getConnection(); PreparedStatement ps=cn.prepareStatement(sql)) {
                bind(ps, false); ps.executeUpdate();
            }
            JOptionPane.showMessageDialog(this,"Thêm dữ liệu thành công.");
            loadData(""); clearFields();
        } catch (Exception ex) { showError(ex); }
    }

    private void updateRecord() {
        try {
            validateFields();
            StringBuilder set=new StringBuilder();
            for (int i=1;i<columns.length;i++) {
                if (set.length()>0) set.append(",");
                set.append(columns[i]).append("=?");
            }
            String sql="UPDATE "+table+" SET "+set+" WHERE "+keyColumn+"=?";
            try (Connection cn=DB.getConnection(); PreparedStatement ps=cn.prepareStatement(sql)) {
                int p=1;
                for (int i=1;i<fields.length;i++) ps.setString(p++, fields[i].getText().trim());
                ps.setString(p, fields[0].getText().trim());
                if (ps.executeUpdate()==0) throw new SQLException("Không tìm thấy bản ghi để cập nhật.");
            }
            JOptionPane.showMessageDialog(this,"Cập nhật thành công.");
            loadData(""); clearFields();
        } catch (Exception ex) { showError(ex); }
    }

    private void deleteRecord() {
        String key=fields[0].getText().trim();
        if (key.isEmpty()) { JOptionPane.showMessageDialog(this,"Hãy chọn bản ghi cần xóa."); return; }
        if (JOptionPane.showConfirmDialog(this,"Xóa bản ghi "+key+"?","Xác nhận",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
        try (Connection cn=DB.getConnection(); PreparedStatement ps=cn.prepareStatement("DELETE FROM "+table+" WHERE "+keyColumn+"=?")) {
            ps.setString(1,key);
            if (ps.executeUpdate()==0) throw new SQLException("Không tìm thấy bản ghi.");
            JOptionPane.showMessageDialog(this,"Đã xóa bản ghi.");
            loadData(""); clearFields();
        } catch (Exception ex) { showError(ex); }
    }

    private void bind(PreparedStatement ps, boolean ignored) throws SQLException {
        for (int i=0;i<fields.length;i++) ps.setString(i+1,fields[i].getText().trim());
    }
    protected void clearFields() { for (JTextField f:fields) f.setText(""); grid.clearSelection(); }
    protected void validateFields() {
        for (int i=0;i<fields.length;i++) if (fields[i].getText().trim().isEmpty())
            throw new IllegalArgumentException(labels[i]+" không được để trống.");
    }
    protected void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}
