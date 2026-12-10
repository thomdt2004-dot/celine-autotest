package vn.celineclosset.dao;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardDAO extends CrudDAO {

    public Map<String, Object> stats() throws SQLException {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("doanhThu", queryOne("SELECT COALESCE(SUM(tongTien),0) AS v FROM DON_HANG WHERE trangThai <> N'Đã hủy'").get("v"));
        stats.put("donHang", queryOne("SELECT COUNT(*) AS v FROM DON_HANG").get("v"));
        stats.put("sanPham", queryOne("SELECT COUNT(*) AS v FROM SAN_PHAM WHERE trangThai=1").get("v"));
        stats.put("khachHang", queryOne("SELECT COUNT(*) AS v FROM TAI_KHOAN WHERE vaiTro='CUSTOMER'").get("v"));
        stats.put("gioHang", queryOne("SELECT COUNT(*) AS v FROM GIO_HANG WHERE trangThai=1").get("v"));
        return stats;
    }
}
