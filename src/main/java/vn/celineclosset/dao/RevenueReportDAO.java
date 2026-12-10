package vn.celineclosset.dao;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * DAO báo cáo doanh thu dành cho Admin.
 * Doanh thu được tính theo các đơn không bị hủy và có trạng thái thanh toán PAID.
 */
public class RevenueReportDAO extends CrudDAO {

    public Map<String, Object> summary(String fromDate, String toDate) throws SQLException {
        List<Object> params = new ArrayList<>();
        String where = dateWhere(params, fromDate, toDate);
        return queryOne("""
                SELECT
                    COUNT(DISTINCT dh.maDH) AS totalOrders,
                    SUM(CASE WHEN dh.trangThai = N'Đã hủy' THEN 1 ELSE 0 END) AS cancelledOrders,
                    SUM(CASE WHEN dh.trangThai = N'Báo lỗi' THEN 1 ELSE 0 END) AS errorOrders,
                    SUM(CASE WHEN COALESCE(tt.trangThai,'PENDING') = 'PAID' THEN 1 ELSE 0 END) AS paidOrders,
                    COALESCE(SUM(CASE WHEN COALESCE(tt.trangThai,'PENDING') = 'PAID' AND dh.trangThai <> N'Đã hủy' THEN dh.tongTien ELSE 0 END),0) AS paidRevenue,
                    COALESCE(SUM(CASE WHEN COALESCE(tt.trangThai,'PENDING') = 'PENDING' AND dh.trangThai <> N'Đã hủy' THEN dh.tongTien ELSE 0 END),0) AS pendingRevenue,
                    COALESCE(SUM(CASE WHEN COALESCE(tt.trangThai,'PENDING') = 'FAILED' THEN dh.tongTien ELSE 0 END),0) AS failedRevenue,
                    COALESCE(AVG(CASE WHEN COALESCE(tt.trangThai,'PENDING') = 'PAID' AND dh.trangThai <> N'Đã hủy' THEN dh.tongTien END),0) AS avgPaidOrder
                FROM DON_HANG dh
                LEFT JOIN THANH_TOAN tt ON tt.maDH = dh.maDH
                WHERE 1=1
                """ + where, params.toArray());
    }

    public List<Map<String, Object>> revenueByDate(String fromDate, String toDate) throws SQLException {
        List<Object> params = new ArrayList<>();
        String where = dateWhere(params, fromDate, toDate);
        return query("""
                SELECT TOP 31
                    CONVERT(VARCHAR(10), CAST(dh.ngayDat AS DATE), 103) AS ngay,
                    COUNT(DISTINCT dh.maDH) AS soDon,
                    COALESCE(SUM(CASE WHEN COALESCE(tt.trangThai,'PENDING') = 'PAID' AND dh.trangThai <> N'Đã hủy' THEN dh.tongTien ELSE 0 END),0) AS doanhThu,
                    COALESCE(SUM(CASE WHEN COALESCE(tt.trangThai,'PENDING') = 'PENDING' AND dh.trangThai <> N'Đã hủy' THEN dh.tongTien ELSE 0 END),0) AS choThanhToan
                FROM DON_HANG dh
                LEFT JOIN THANH_TOAN tt ON tt.maDH = dh.maDH
                WHERE 1=1
                """ + where + """
                GROUP BY CAST(dh.ngayDat AS DATE)
                ORDER BY CAST(dh.ngayDat AS DATE) DESC
                """, params.toArray());
    }

    public List<Map<String, Object>> revenueByCategory(String fromDate, String toDate) throws SQLException {
        List<Object> params = new ArrayList<>();
        String where = dateWhere(params, fromDate, toDate);
        return query("""
                SELECT TOP 10
                    dm.maDM,
                    dm.tenDM,
                    SUM(ct.soLuong) AS soLuongBan,
                    COALESCE(SUM(ct.thanhTien),0) AS doanhThu
                FROM CHI_TIET_DON_HANG ct
                JOIN DON_HANG dh ON dh.maDH = ct.maDH
                JOIN SAN_PHAM sp ON sp.maSP = ct.maSP
                JOIN DANH_MUC dm ON dm.maDM = sp.maDM
                LEFT JOIN THANH_TOAN tt ON tt.maDH = dh.maDH
                WHERE 1=1
                """ + where + """
                  AND COALESCE(tt.trangThai,'PENDING') = 'PAID'
                  AND dh.trangThai <> N'Đã hủy'
                GROUP BY dm.maDM, dm.tenDM
                ORDER BY doanhThu DESC, soLuongBan DESC
                """, params.toArray());
    }

    public List<Map<String, Object>> topProducts(String fromDate, String toDate) throws SQLException {
        List<Object> params = new ArrayList<>();
        String where = dateWhere(params, fromDate, toDate);
        return query("""
                SELECT TOP 10
                    sp.maSP,
                    sp.tenSP,
                    dm.maDM,
                    dm.tenDM,
                    SUM(ct.soLuong) AS soLuongBan,
                    COALESCE(SUM(ct.thanhTien),0) AS doanhThu
                FROM CHI_TIET_DON_HANG ct
                JOIN DON_HANG dh ON dh.maDH = ct.maDH
                JOIN SAN_PHAM sp ON sp.maSP = ct.maSP
                LEFT JOIN DANH_MUC dm ON dm.maDM = sp.maDM
                LEFT JOIN THANH_TOAN tt ON tt.maDH = dh.maDH
                WHERE 1=1
                """ + where + """
                  AND COALESCE(tt.trangThai,'PENDING') = 'PAID'
                  AND dh.trangThai <> N'Đã hủy'
                GROUP BY sp.maSP, sp.tenSP, dm.maDM, dm.tenDM
                ORDER BY doanhThu DESC, soLuongBan DESC
                """, params.toArray());
    }

    public List<Map<String, Object>> paymentStatusStats(String fromDate, String toDate) throws SQLException {
        List<Object> params = new ArrayList<>();
        String where = dateWhere(params, fromDate, toDate);
        return query("""
                SELECT
                    COALESCE(tt.trangThai,'PENDING') AS trangThaiThanhToan,
                    COUNT(DISTINCT dh.maDH) AS soDon,
                    COALESCE(SUM(dh.tongTien),0) AS tongTien
                FROM DON_HANG dh
                LEFT JOIN THANH_TOAN tt ON tt.maDH = dh.maDH
                WHERE 1=1
                """ + where + """
                GROUP BY COALESCE(tt.trangThai,'PENDING')
                ORDER BY soDon DESC
                """, params.toArray());
    }

    public List<Map<String, Object>> orderStatusStats(String fromDate, String toDate) throws SQLException {
        List<Object> params = new ArrayList<>();
        String where = dateWhere(params, fromDate, toDate);
        return query("""
                SELECT
                    dh.trangThai,
                    COUNT(DISTINCT dh.maDH) AS soDon,
                    COALESCE(SUM(dh.tongTien),0) AS tongTien
                FROM DON_HANG dh
                LEFT JOIN THANH_TOAN tt ON tt.maDH = dh.maDH
                WHERE 1=1
                """ + where + """
                GROUP BY dh.trangThai
                ORDER BY soDon DESC
                """, params.toArray());
    }

    public List<Map<String, Object>> recentPaidOrders(String fromDate, String toDate) throws SQLException {
        List<Object> params = new ArrayList<>();
        String where = dateWhere(params, fromDate, toDate);
        return query("""
                SELECT TOP 20
                    dh.maDH, dh.ngayDat, dh.hoTenNhan, dh.soDienThoaiNhan, dh.tongTien,
                    dh.trangThai, dh.phuongThucThanhToan,
                    tk.email,
                    COALESCE(tt.trangThai,'PENDING') AS trangThaiThanhToan,
                    tt.ngayThanhToan
                FROM DON_HANG dh
                JOIN TAI_KHOAN tk ON tk.maTK = dh.maTK
                LEFT JOIN THANH_TOAN tt ON tt.maDH = dh.maDH
                WHERE 1=1
                """ + where + """
                ORDER BY dh.ngayDat DESC, dh.maDH DESC
                """, params.toArray());
    }

    private String dateWhere(List<Object> params, String fromDate, String toDate) {
        StringBuilder where = new StringBuilder();
        if (fromDate != null && !fromDate.isBlank()) {
            where.append(" AND dh.ngayDat >= CAST(? AS DATE) ");
            params.add(fromDate);
        }
        if (toDate != null && !toDate.isBlank()) {
            where.append(" AND dh.ngayDat < DATEADD(DAY, 1, CAST(? AS DATE)) ");
            params.add(toDate);
        }
        return where.toString();
    }
}
