package vn.celineclosset.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Lớp tiện ích dùng chung để tạo kết nối SQL Server.
 * Có thể cấu hình bằng System Property hoặc biến môi trường:
 * DB_URL, DB_USER, DB_PASSWORD.
 */
public final class DBUtil {
    private static final String DRIVER = "com.microsoft.sqlserver.jdbc.SQLServerDriver";
    private static final String URL = value("DB_URL", "jdbc:sqlserver://localhost:1433;databaseName=CelineClossetDB;encrypt=true;trustServerCertificate=true;");
    private static final String USER = value("DB_USER", "sa");
    private static final String PASSWORD = value("DB_PASSWORD", "1234");

    static {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("Không tìm thấy SQL Server JDBC Driver: " + e.getMessage());
        }
    }

    private DBUtil() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static String value(String key, String defaultValue) {
        String v = System.getProperty(key);
        if (v != null && !v.isBlank()) {
            return v;
        }
        v = System.getenv(key);
        if (v != null && !v.isBlank()) {
            return v;
        }
        return defaultValue;
    }
}
