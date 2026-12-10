package vn.celineclosset.dao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class OrderDAO extends CrudDAO {

    public int createOrder(int maTK, String name, String phone, String address, String note, String payment) throws SQLException {
        return createOrder(maTK, name, phone, address, note, payment, null, null);
    }

    public int createOrder(int maTK, String name, String phone, String address, String note, String payment,
                           String[] selectedItemIds, String voucherCode) throws SQLException {
        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try {
                int maGH = getOrCreateCart(connection, maTK);
                List<Integer> selectedIds = parseIds(selectedItemIds);
                List<Map<String, Object>> items = cartItems(connection, maGH, selectedIds);
                if (items.isEmpty()) {
                    throw new SQLException("Bạn chưa chọn sản phẩm để đặt hàng");
                }
                BigDecimal originalTotal = cartTotal(items);
                BigDecimal discount = voucherDiscount(voucherCode, originalTotal);
                BigDecimal total = originalTotal.subtract(discount).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
                String finalNote = buildOrderNote(note, voucherCode, discount, originalTotal);

                int maDH = insertOrder(connection, maTK, name, phone, address, finalNote, payment, total);
                insertOrderItems(connection, maDH, items);
                insertPayment(connection, maDH, payment, total);
                clearCartItems(connection, maGH, selectedIds, items);
                connection.commit();
                return maDH;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private int getOrCreateCart(Connection connection, int maTK) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("SELECT maGH FROM GIO_HANG WHERE maTK=? AND trangThai=1")) {
            ps.setInt(1, maTK);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("maGH");
                }
            }
        }
        try (PreparedStatement ps = connection.prepareStatement("INSERT INTO GIO_HANG(maTK,trangThai) VALUES(?,1)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, maTK);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Không tạo được giỏ hàng");
    }

    private List<Map<String, Object>> cartItems(Connection connection, int maGH, List<Integer> selectedIds) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT ct.*, sp.tenSP, sp.hinhAnh
                FROM CHI_TIET_GIO_HANG ct
                JOIN SAN_PHAM sp ON ct.maSP=sp.maSP
                WHERE ct.maGH=?
                """);
        if (selectedIds != null && !selectedIds.isEmpty()) {
            sql.append(" AND ct.maCTGH IN (").append(placeholders(selectedIds.size())).append(") ");
        }
        sql.append(" ORDER BY ct.maCTGH DESC");

        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            ps.setInt(1, maGH);
            if (selectedIds != null && !selectedIds.isEmpty()) {
                for (int i = 0; i < selectedIds.size(); i++) {
                    ps.setInt(i + 2, selectedIds.get(i));
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Map<String, Object>> rows = new ArrayList<>();
                while (rs.next()) {
                    rows.add(toRow(rs));
                }
                return rows;
            }
        }
    }

    private BigDecimal cartTotal(List<Map<String, Object>> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (Map<String, Object> item : items) {
            total = total.add((BigDecimal) item.get("thanhTien"));
        }
        return total;
    }

    public BigDecimal voucherDiscount(String voucherCode, BigDecimal total) {
        if (voucherCode == null || voucherCode.isBlank() || total == null || total.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        String code = voucherCode.trim().toUpperCase();
        BigDecimal discount = BigDecimal.ZERO;
        if ("CELINE10".equals(code)) {
            discount = total.multiply(new BigDecimal("0.10"));
            BigDecimal max = new BigDecimal("100000");
            if (discount.compareTo(max) > 0) {
                discount = max;
            }
        } else if ("FREESHIP".equals(code)) {
            discount = new BigDecimal("30000");
        } else if ("WELCOME50".equals(code)) {
            discount = new BigDecimal("50000");
        }
        if (discount.compareTo(total) > 0) {
            discount = total;
        }
        return discount.setScale(2, RoundingMode.HALF_UP);
    }

    public boolean validVoucher(String voucherCode) {
        if (voucherCode == null || voucherCode.isBlank()) {
            return true;
        }
        String code = voucherCode.trim().toUpperCase();
        return "CELINE10".equals(code) || "FREESHIP".equals(code) || "WELCOME50".equals(code);
    }

    private String buildOrderNote(String note, String voucherCode, BigDecimal discount, BigDecimal originalTotal) {
        StringBuilder builder = new StringBuilder();
        if (note != null && !note.isBlank()) {
            builder.append(note.trim());
        }
        if (voucherCode != null && !voucherCode.isBlank() && discount != null && discount.compareTo(BigDecimal.ZERO) > 0) {
            if (builder.length() > 0) {
                builder.append(" | ");
            }
            builder.append("Voucher: ").append(voucherCode.trim().toUpperCase())
                    .append(" - Giảm: ").append(discount.stripTrailingZeros().toPlainString())
                    .append(" - Tạm tính: ").append(originalTotal.stripTrailingZeros().toPlainString());
        }
        return builder.toString();
    }

    private int insertOrder(Connection connection, int maTK, String name, String phone, String address,
                            String note, String payment, BigDecimal total) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("""
                INSERT INTO DON_HANG(tongTien,trangThai,phuongThucThanhToan,maTK,hoTenNhan,soDienThoaiNhan,diaChiNhan,ghiChu)
                VALUES(?,N'Chờ xác nhận',?,?,?,?,?,?)
                """, Statement.RETURN_GENERATED_KEYS)) {
            ps.setBigDecimal(1, total);
            ps.setString(2, payment);
            ps.setInt(3, maTK);
            ps.setNString(4, name);
            ps.setString(5, phone);
            ps.setNString(6, address);
            ps.setNString(7, note);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Không tạo được đơn hàng");
    }

    private void insertOrderItems(Connection connection, int maDH, List<Map<String, Object>> items) throws SQLException {
        try (PreparedStatement detail = connection.prepareStatement("""
                    INSERT INTO CHI_TIET_DON_HANG(maDH,maSP,soLuong,donGia,thanhTien)
                    VALUES(?,?,?,?,?)
                """);
             PreparedStatement stock = connection.prepareStatement("""
                    UPDATE SAN_PHAM
                    SET soLuongTon=CASE WHEN soLuongTon>=? THEN soLuongTon-? ELSE soLuongTon END
                    WHERE maSP=?
                """)) {
            for (Map<String, Object> item : items) {
                detail.setInt(1, maDH);
                detail.setObject(2, item.get("maSP"));
                detail.setObject(3, item.get("soLuong"));
                detail.setObject(4, item.get("donGia"));
                detail.setObject(5, item.get("thanhTien"));
                detail.addBatch();

                int quantity = ((Number) item.get("soLuong")).intValue();
                stock.setInt(1, quantity);
                stock.setInt(2, quantity);
                stock.setObject(3, item.get("maSP"));
                stock.addBatch();
            }
            detail.executeBatch();
            stock.executeBatch();
        }
    }

    private void insertPayment(Connection connection, int maDH, String payment, BigDecimal total) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("INSERT INTO THANH_TOAN(maDH,phuongThuc,soTien,trangThai) VALUES(?,?,?,'PENDING')")) {
            ps.setInt(1, maDH);
            ps.setString(2, payment);
            ps.setBigDecimal(3, total);
            ps.executeUpdate();
        }
    }

    private void clearCartItems(Connection connection, int maGH, List<Integer> selectedIds, List<Map<String, Object>> orderedItems) throws SQLException {
        List<Integer> ids = selectedIds == null || selectedIds.isEmpty() ? new ArrayList<>() : selectedIds;
        if (ids.isEmpty()) {
            for (Map<String, Object> item : orderedItems) {
                ids.add(((Number) item.get("maCTGH")).intValue());
            }
        }
        if (ids.isEmpty()) {
            return;
        }
        String sql = "DELETE FROM CHI_TIET_GIO_HANG WHERE maGH=? AND maCTGH IN (" + placeholders(ids.size()) + ")";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, maGH);
            for (int i = 0; i < ids.size(); i++) {
                ps.setInt(i + 2, ids.get(i));
            }
            ps.executeUpdate();
        }
    }

    public List<Map<String, Object>> myOrders(int maTK) throws SQLException {
        return query("""
                SELECT dh.*, COALESCE(tt.trangThai,'PENDING') AS trangThaiThanhToan
                FROM DON_HANG dh
                LEFT JOIN THANH_TOAN tt ON tt.maDH=dh.maDH
                WHERE dh.maTK=?
                ORDER BY dh.maDH DESC
                """, maTK);
    }

    public Map<String, Object> myOrderById(int maTK, int maDH) throws SQLException {
        return queryOne("""
                SELECT dh.*, COALESCE(tt.trangThai,'PENDING') AS trangThaiThanhToan,
                       tt.ngayThanhToan, tt.soTien AS soTienThanhToan
                FROM DON_HANG dh
                LEFT JOIN THANH_TOAN tt ON tt.maDH=dh.maDH
                WHERE dh.maTK=? AND dh.maDH=?
                """, maTK, maDH);
    }

    public List<Map<String, Object>> customerOrders(int maTK) throws SQLException {
        return query("SELECT * FROM DON_HANG WHERE maTK=? ORDER BY maDH DESC", maTK);
    }

    public List<Map<String, Object>> allOrders() throws SQLException {
        return adminOrders(null, null, null);
    }

    public List<Map<String, Object>> adminOrders(String q, String orderStatus, String paymentStatus) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT dh.*, tk.hoTen AS tenTaiKhoan, tk.email,
                       tt.maTT, tt.phuongThuc AS phuongThucTT,
                       tt.soTien AS soTienThanhToan, tt.ngayThanhToan,
                       COALESCE(tt.trangThai,'PENDING') AS trangThaiThanhToan
                FROM DON_HANG dh
                JOIN TAI_KHOAN tk ON dh.maTK=tk.maTK
                LEFT JOIN THANH_TOAN tt ON tt.maDH=dh.maDH
                WHERE 1=1
                """);
        List<Object> params = new ArrayList<>();
        if (orderStatus != null && !orderStatus.isBlank()) {
            sql.append("AND dh.trangThai=? ");
            params.add(orderStatus);
        }
        if (paymentStatus != null && !paymentStatus.isBlank()) {
            sql.append("AND COALESCE(tt.trangThai,'PENDING')=? ");
            params.add(paymentStatus);
        }
        if (q != null && !q.trim().isEmpty()) {
            String like = "%" + q.trim() + "%";
            sql.append("AND (CAST(dh.maDH AS VARCHAR(20)) LIKE ? OR dh.hoTenNhan LIKE ? OR dh.soDienThoaiNhan LIKE ? OR tk.hoTen LIKE ? OR tk.email LIKE ?) ");
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append("ORDER BY dh.maDH DESC");
        return query(sql.toString(), params.toArray());
    }

    public Map<String, Object> orderById(int maDH) throws SQLException {
        return queryOne("""
                SELECT dh.*, tk.hoTen AS tenTaiKhoan, tk.email,
                       tt.maTT, tt.phuongThuc AS phuongThucTT,
                       tt.soTien AS soTienThanhToan, tt.ngayThanhToan,
                       COALESCE(tt.trangThai,'PENDING') AS trangThaiThanhToan
                FROM DON_HANG dh
                JOIN TAI_KHOAN tk ON dh.maTK=tk.maTK
                LEFT JOIN THANH_TOAN tt ON tt.maDH=dh.maDH
                WHERE dh.maDH=?
                """, maDH);
    }

    public List<Map<String, Object>> ordersForTracking(String q, String status) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT dh.*, tk.hoTen AS tenTaiKhoan, tk.email,
                       COALESCE(tt.trangThai,'PENDING') AS trangThaiThanhToan
                FROM DON_HANG dh
                JOIN TAI_KHOAN tk ON dh.maTK=tk.maTK
                LEFT JOIN THANH_TOAN tt ON tt.maDH=dh.maDH
                WHERE 1=1
                """);
        List<Object> params = new ArrayList<>();
        if (status != null && !status.isBlank()) {
            sql.append("AND dh.trangThai=? ");
            params.add(status);
        }
        if (q != null && !q.trim().isEmpty()) {
            String like = "%" + q.trim() + "%";
            sql.append("AND (CAST(dh.maDH AS VARCHAR(20)) LIKE ? OR dh.hoTenNhan LIKE ? OR dh.soDienThoaiNhan LIKE ? OR tk.hoTen LIKE ? OR tk.email LIKE ?) ");
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append("ORDER BY dh.maDH DESC");
        return query(sql.toString(), params.toArray());
    }

    public List<Map<String, Object>> orderItems(int maDH) throws SQLException {
        return query("""
                SELECT ct.*, sp.tenSP, sp.hinhAnh, sp.maDM, dm.tenDM
                FROM CHI_TIET_DON_HANG ct
                JOIN SAN_PHAM sp ON ct.maSP=sp.maSP
                LEFT JOIN DANH_MUC dm ON dm.maDM=sp.maDM
                WHERE ct.maDH=?
                ORDER BY ct.maCTDH DESC
                """, maDH);
    }

    public void updateOrderStatus(int maDH, String status) throws SQLException {
        executeUpdate("UPDATE DON_HANG SET trangThai=? WHERE maDH=?", status, maDH);
    }

    public void updatePaymentStatus(int maDH, String paymentStatus) throws SQLException {
        int updated;
        if ("PAID".equals(paymentStatus)) {
            updated = executeUpdate("UPDATE THANH_TOAN SET trangThai='PAID', ngayThanhToan=GETDATE() WHERE maDH=?", maDH);
        } else {
            updated = executeUpdate("UPDATE THANH_TOAN SET trangThai=?, ngayThanhToan=NULL WHERE maDH=?", paymentStatus, maDH);
        }
        if (updated == 0) {
            if ("PAID".equals(paymentStatus)) {
                executeUpdate("""
                        INSERT INTO THANH_TOAN(maDH,phuongThuc,soTien,ngayThanhToan,trangThai)
                        SELECT maDH, phuongThucThanhToan, tongTien, GETDATE(), 'PAID'
                        FROM DON_HANG WHERE maDH=?
                        """, maDH);
            } else {
                executeUpdate("""
                        INSERT INTO THANH_TOAN(maDH,phuongThuc,soTien,trangThai)
                        SELECT maDH, phuongThucThanhToan, tongTien, ?
                        FROM DON_HANG WHERE maDH=?
                        """, paymentStatus, maDH);
            }
        }
    }

    public void cancelOrder(int maDH, String reason) throws SQLException {
        String text = cleanNote(reason);
        executeUpdate("""
                UPDATE DON_HANG
                SET trangThai=N'Đã hủy',
                    ghiChu=CONCAT(ISNULL(ghiChu,N''), CASE WHEN ISNULL(ghiChu,N'')='' THEN N'' ELSE N' | ' END, N'Lý do hủy: ', ?)
                WHERE maDH=?
                """, text, maDH);
        executeUpdate("UPDATE THANH_TOAN SET trangThai='CANCELLED' WHERE maDH=?", maDH);
    }

    public void reportOrderError(int maDH, String errorNote) throws SQLException {
        String text = cleanNote(errorNote);
        executeUpdate("""
                UPDATE DON_HANG
                SET trangThai=N'Báo lỗi',
                    ghiChu=CONCAT(ISNULL(ghiChu,N''), CASE WHEN ISNULL(ghiChu,N'')='' THEN N'' ELSE N' | ' END, N'Báo lỗi: ', ?)
                WHERE maDH=?
                """, text, maDH);
        executeUpdate("UPDATE THANH_TOAN SET trangThai='FAILED' WHERE maDH=?", maDH);
    }

    private String cleanNote(String note) {
        if (note == null || note.isBlank()) {
            return "Không có ghi chú";
        }
        return note.trim();
    }

    private List<Integer> parseIds(String[] values) {
        if (values == null) {
            return Collections.emptyList();
        }
        List<Integer> ids = new ArrayList<>();
        for (String value : values) {
            try {
                if (value != null && !value.isBlank()) {
                    ids.add(Integer.parseInt(value.trim()));
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return ids;
    }

    private String placeholders(int size) {
        return String.join(",", Collections.nCopies(size, "?"));
    }
}
