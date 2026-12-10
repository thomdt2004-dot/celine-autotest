package vn.celineclosset.dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class ProductDAO extends CrudDAO {

    public List<Map<String, Object>> products(String q, String cat, boolean admin) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT sp.*, dm.tenDM FROM SAN_PHAM sp LEFT JOIN DANH_MUC dm ON sp.maDM=dm.maDM WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (admin) {
            sql.append("AND sp.trangThai<>2 ");
        } else {
            sql.append("AND sp.trangThai=1 AND dm.trangThai=1 ");
        }
        if (q != null && !q.trim().isEmpty()) {
            String like = "%" + q.trim() + "%";
            sql.append("AND (sp.tenSP LIKE ? OR sp.moTa LIKE ? OR sp.mauSac LIKE ? OR dm.tenDM LIKE ?) ");
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (cat != null && !cat.isBlank()) {
            sql.append("AND sp.maDM=? ");
            params.add(Integer.parseInt(cat));
        }
        sql.append("ORDER BY sp.maSP DESC");
        return query(sql.toString(), params.toArray());
    }

    public List<Map<String, Object>> latestProducts() throws SQLException {
        return query("""
                SELECT TOP 8 sp.*, dm.tenDM
                FROM SAN_PHAM sp
                LEFT JOIN DANH_MUC dm ON sp.maDM=dm.maDM
                WHERE sp.trangThai=1 AND dm.trangThai=1
                ORDER BY sp.maSP DESC
                """);
    }

    public Map<String, Object> product(int id) throws SQLException {
        return queryOne("SELECT sp.*, dm.tenDM FROM SAN_PHAM sp LEFT JOIN DANH_MUC dm ON sp.maDM=dm.maDM WHERE sp.maSP=?", id);
    }

    public void saveProduct(String maSP, String tenSP, String moTa, String donGia, String soLuongTon,
                            String trangThai, String tenDM, String hinhAnh, String mauSac,
                            String kichThuoc, String chatLieu) throws SQLException {
        int maDM = findOrCreateCategory(tenDM);
        String imagePath = hinhAnh == null ? "" : hinhAnh.trim();
        Object[] data = new Object[]{
                text(tenSP),
                text(moTa),
                new BigDecimal(numberText(donGia, "0")),
                Integer.parseInt(numberText(soLuongTon, "0")),
                Integer.parseInt(numberText(trangThai, "1")),
                maDM,
                imagePath,
                text(mauSac),
                text(kichThuoc),
                text(chatLieu)
        };
        if (maSP == null || maSP.isBlank()) {
            executeUpdate("""
                    INSERT INTO SAN_PHAM(tenSP,moTa,donGia,soLuongTon,trangThai,maDM,hinhAnh,mauSac,kichThuoc,chatLieu)
                    VALUES(?,?,?,?,?,?,?,?,?,?)
                    """, data);
        } else {
            Object[] all = Arrays.copyOf(data, data.length + 1);
            all[all.length - 1] = Integer.parseInt(maSP);
            executeUpdate("""
                    UPDATE SAN_PHAM
                    SET tenSP=?,moTa=?,donGia=?,soLuongTon=?,trangThai=?,maDM=?,hinhAnh=?,mauSac=?,kichThuoc=?,chatLieu=?
                    WHERE maSP=?
                    """, all);
        }
    }

    public void setProductStatus(int id, int status) throws SQLException {
        executeUpdate("UPDATE SAN_PHAM SET trangThai=? WHERE maSP=?", status, id);
    }

    public void deleteProduct(int id) throws SQLException {
        // Xóa mềm: sản phẩm biến mất khỏi trang quản lý và website,
        // nhưng vẫn giữ được lịch sử đơn hàng/giỏ hàng có liên quan.
        setProductStatus(id, 2);
    }

    private int findOrCreateCategory(String tenDM) throws SQLException {
        String categoryName = text(tenDM);
        if (categoryName.isBlank()) {
            categoryName = "Chưa phân loại";
        }
        Map<String, Object> row = queryOne("SELECT TOP 1 maDM, trangThai FROM DANH_MUC WHERE tenDM=? ORDER BY maDM DESC", categoryName);
        if (row != null) {
            int maDM = ((Number) row.get("maDM")).intValue();
            executeUpdate("UPDATE DANH_MUC SET trangThai=1 WHERE maDM=?", maDM);
            return maDM;
        }
        return insertAndReturnId("INSERT INTO DANH_MUC(tenDM,moTa,trangThai) VALUES(?,?,1)",
                categoryName, "Danh mục được tạo nhanh từ trang quản lý sản phẩm");
    }

    private String text(String value) {
        return value == null ? "" : value.trim();
    }

    private String numberText(String value, String defaultValue) {
        String text = text(value).replace(",", "");
        return text.isBlank() ? defaultValue : text;
    }
}
