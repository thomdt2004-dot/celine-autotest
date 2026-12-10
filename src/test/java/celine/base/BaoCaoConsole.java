package celine.base;

import java.util.ArrayList;
import java.util.List;

import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.TestPlan;

/**
 * Xuat BAO CAO ra Console (Eclipse / Maven / GitHub Actions) cho MOI test: JUnit, TestNG, Selenium.
 * Tu dong bat qua file src/test/resources/META-INF/services/org.junit.platform.launcher.TestExecutionListener
 * Vi du:
 *   [PASS] TC01 - Khach hang dang nhap hop le (2.1s)
 *   [FAIL] TC18 - [BUG] Ho ten chi toan khoang trang -> BUG: Ho ten toan khoang trang van dang ky thanh cong
 *   ===== TONG KET: 105 test | Pass 95 | Fail 10 =====   (chi tinh test duoc chon chay, 1 lan cho ca lan chay)
 */
public class BaoCaoConsole implements TestExecutionListener {

    // static: Eclipse co the tao nhieu lan chay (test plan) trong cung 1 JVM -> cong don, chi in 1 tong ket
    private static int pass, fail;
    private static final List<String> dsFail = new ArrayList<>();
    private static boolean daDangKyIn;
    private final java.util.Map<String, Long> batDau = new java.util.HashMap<>();
    private TestPlan plan;

    /** Ten hien thi; dong du lieu TestNG DataProvider ("[0] ...") thi them ten method cha, vd "NG01_soDienThoai [0] ...". */
    private String ten(TestIdentifier id) {
        String n = id.getDisplayName();
        if (n.startsWith("[") && plan != null)
            n = plan.getParent(id).map(TestIdentifier::getDisplayName).orElse("").replaceAll("\\(.*\\)", "") + " " + n;
        return n;
    }

    @Override
    public void testPlanExecutionStarted(TestPlan plan) {
        this.plan = plan;
        synchronized (BaoCaoConsole.class) {
            if (daDangKyIn) return;
            daDangKyIn = true;
            System.out.println("\n===== BAT DAU KIEM THU CELINE CLOSET" + (KiemSoatTest.dangLoc() ? " (chi chay: " + KiemSoatTest.danhSach() + ")" : "") + " =====");
            // Chay trong Eclipse: in tong ket 1 lan khi JVM ket thuc. Chay Maven (surefire): in o testPlanExecutionFinished.
            if (System.getProperty("surefire.test.class.path") == null && System.getProperty("basedir") == null)
                Runtime.getRuntime().addShutdownHook(new Thread(BaoCaoConsole::inTongKet));
        }
    }

    @Override
    public void executionStarted(TestIdentifier id) {
        if (id.isTest()) batDau.put(id.getUniqueId(), System.currentTimeMillis());
    }

    @Override
    public void executionSkipped(TestIdentifier id, String reason) {
        // Test khong duoc chon (CHAY_TC) -> khong in, khong tinh
    }

    @Override
    public void executionFinished(TestIdentifier id, TestExecutionResult kq) {
        if (!id.isTest()) return;
        long giay = System.currentTimeMillis() - batDau.getOrDefault(id.getUniqueId(), System.currentTimeMillis());
        String ten = ten(id) + String.format(" (%.1fs)", giay / 1000.0);
        if (kq.getStatus() == TestExecutionResult.Status.ABORTED) return;   // TestNG bo qua (khong duoc chon)
        if (kq.getStatus() == TestExecutionResult.Status.SUCCESSFUL) {
            pass++;
            System.out.println("[PASS] " + ten);
        } else {
            fail++;
            String lyDo = kq.getThrowable().map(t -> String.valueOf(t.getMessage()).split("\\R")[0]).orElse("");
            System.out.println("[FAIL] " + ten + " -> " + lyDo);
            dsFail.add(ten(id));
        }
    }

    @Override
    public void testPlanExecutionFinished(TestPlan plan) {
        if (System.getProperty("surefire.test.class.path") != null || System.getProperty("basedir") != null) inTongKet();
    }

    static synchronized void inTongKet() {
        System.out.println("\n===== TONG KET: " + (pass + fail) + " test | Pass " + pass + " | Fail " + fail + " =====");
        if (!dsFail.isEmpty()) {
            System.out.println("Danh sach Fail (bug):");
            dsFail.forEach(t -> System.out.println("  - " + t));
        }
        System.out.println("Bao cao HTML: reports/ExtentReport.html | Anh chup: screenshots/pass, screenshots/fail\n");
    }
}
