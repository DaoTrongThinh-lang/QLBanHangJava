package vn.edu.qlbh.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DB {
    private static final String URL = System.getenv().getOrDefault(
        "QLBH_DB_URL",
        "jdbc:sqlserver://localhost:1433;databaseName=QLBanHang;encrypt=true;trustServerCertificate=true"
    );
    private static final String USER = System.getenv().getOrDefault("QLBH_DB_USER", "sa");
    private static final String PASSWORD = System.getenv().getOrDefault("QLBH_DB_PASSWORD", "your_password");

    private DB() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
