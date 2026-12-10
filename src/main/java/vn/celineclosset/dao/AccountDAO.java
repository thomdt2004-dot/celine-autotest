package vn.celineclosset.dao;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AccountDAO extends CrudDAO {

    public Map<String, Object> login(String email, String hash) throws SQLException {
        return queryOne("SELECT * FROM TAI_KHOAN WHERE email=? AND matKhau=? AND trangThai=1", cleanEmail(email), hash);
    }

    public boolean emailExists(String email) throws SQLException {
        return queryOne("SELECT maTK FROM TAI_KHOAN WHERE email=?", cleanEmail(email)) != null;
    }

    public boolean emailExistsForOtherAccount(String email, String maTK) throws SQLException {
        int id = parseId(maTK);
        return queryOne("SELECT maTK FROM TAI_KHOAN WHERE email=? AND maTK<>?", cleanEmail(email), id) != null;
    }

    public void register(String hoTen, String email, String hash, String phone) throws SQLException {
        executeUpdate("INSERT INTO TAI_KHOAN(hoTen,email,matKhau,soDienThoai,vaiTro,trangThai) VALUES(?,?,?,?, 'CUSTOMER', 1)",
                text(hoTen), cleanEmail(email), hash, text(phone));
    }

    public List<Map<String, Object>> staff() throws SQLException {
        return query("SELECT * FROM TAI_KHOAN WHERE vaiTro <> 'CUSTOMER' AND trangThai<>2 ORDER BY maTK DESC");
    }

    public Map<String, Object> staffById(int maTK) throws SQLException {
        return queryOne("SELECT * FROM TAI_KHOAN WHERE maTK=? AND vaiTro <> 'CUSTOMER' AND trangThai<>2", maTK);
    }

    public void saveStaff(String maTK, String hoTen, String email, String hash, String phone, String role) throws SQLException {
        int id = parseId(maTK);
        String fullName = text(hoTen);
        String cleanEmail = cleanEmail(email);
        String cleanPhone = text(phone);
        String cleanRole = role == null || role.isBlank() ? "STAFF" : role.trim();

        if (id <= 0) {
            executeUpdate("INSERT INTO TAI_KHOAN(hoTen,email,matKhau,soDienThoai,vaiTro,trangThai) VALUES(?,?,?,?,?,1)",
                    fullName, cleanEmail, hash, cleanPhone, cleanRole);
        } else if (hash == null || hash.isBlank()) {
            executeUpdate("UPDATE TAI_KHOAN SET hoTen=?, email=?, soDienThoai=?, vaiTro=? WHERE maTK=? AND vaiTro <> 'CUSTOMER'",
                    fullName, cleanEmail, cleanPhone, cleanRole, id);
        } else {
            executeUpdate("UPDATE TAI_KHOAN SET hoTen=?, email=?, matKhau=?, soDienThoai=?, vaiTro=? WHERE maTK=? AND vaiTro <> 'CUSTOMER'",
                    fullName, cleanEmail, hash, cleanPhone, cleanRole, id);
        }
    }

    public void toggleStaff(int maTK, int status) throws SQLException {
        executeUpdate("UPDATE TAI_KHOAN SET trangThai=? WHERE maTK=? AND vaiTro <> 'CUSTOMER'", status, maTK);
    }

    public List<Map<String, Object>> customers(String q) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT tk.*, COUNT(dh.maDH) AS soDonHang,
                       COALESCE(SUM(CASE WHEN dh.trangThai <> N'Đã hủy' THEN dh.tongTien ELSE 0 END),0) AS tongChiTieu
                FROM TAI_KHOAN tk
                LEFT JOIN DON_HANG dh ON tk.maTK=dh.maTK
                WHERE tk.vaiTro='CUSTOMER'
                """);
        List<Object> params = new ArrayList<>();
        if (q != null && !q.trim().isEmpty()) {
            String like = "%" + q.trim() + "%";
            sql.append("AND (tk.hoTen LIKE ? OR tk.email LIKE ? OR tk.soDienThoai LIKE ?) ");
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append("GROUP BY tk.maTK, tk.hoTen, tk.email, tk.matKhau, tk.soDienThoai, tk.diaChiMacDinh, tk.hinhDaiDien, tk.vaiTro, tk.trangThai, tk.ngayTao ");
        sql.append("ORDER BY tk.maTK DESC");
        return query(sql.toString(), params.toArray());
    }

    public Map<String, Object> customer(int maTK) throws SQLException {
        return queryOne("SELECT * FROM TAI_KHOAN WHERE maTK=? AND vaiTro='CUSTOMER'", maTK);
    }

    public void saveCustomer(String hoTen, String email, String hash, String phone) throws SQLException {
        executeUpdate("INSERT INTO TAI_KHOAN(hoTen,email,matKhau,soDienThoai,vaiTro,trangThai) VALUES(?,?,?,?, 'CUSTOMER', 1)",
                text(hoTen), cleanEmail(email), hash, text(phone));
    }

    public void toggleCustomer(int maTK, int status) throws SQLException {
        executeUpdate("UPDATE TAI_KHOAN SET trangThai=? WHERE maTK=? AND vaiTro='CUSTOMER'", status, maTK);
    }

    public Map<String, Object> accountById(int maTK) throws SQLException {
        return queryOne("SELECT * FROM TAI_KHOAN WHERE maTK=? AND trangThai=1", maTK);
    }

    public void updateProfile(int maTK, String hoTen, String email, String phone, String diaChiMacDinh, String hinhDaiDien) throws SQLException {
        executeUpdate("""
                UPDATE TAI_KHOAN
                SET hoTen=?, email=?, soDienThoai=?, diaChiMacDinh=?, hinhDaiDien=COALESCE(?, hinhDaiDien)
                WHERE maTK=?
                """,
                text(hoTen), cleanEmail(email), text(phone), text(diaChiMacDinh), emptyToNull(hinhDaiDien), maTK);
    }

    public void updatePassword(int maTK, String hash) throws SQLException {
        executeUpdate("UPDATE TAI_KHOAN SET matKhau=? WHERE maTK=?", hash, maTK);
    }

    private int parseId(String value) {
        try {
            return value == null || value.isBlank() ? 0 : Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String cleanEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    private String text(String value) {
        return value == null ? "" : value.trim();
    }

    private String emptyToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
