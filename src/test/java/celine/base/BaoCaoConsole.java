package celine.base;

import java.util.ArrayList;
import java.util.List;

import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.TestPlan;

/**
 * In BAO CAO ra Console: moi test chay xong in 1 dong PASS/FAIL, het lan chay in 1 dong TONG KET.
 * JUnit tu goi lop nay (khai bao trong src/test/resources/META-INF/services/org.junit.platform.launcher.TestExecutionListener).
 * Test khong duoc chon trong CHAY_TC thi khong chay -> khong in, khong tinh.
 */
public class BaoCaoConsole implements TestExecutionListener {

    static int pass, fail;
    static List<String> dsFail = new ArrayList<>();

    @Override
    public void testPlanExecutionStarted(TestPlan plan) {
        System.out.println("\n===== BAT DAU KIEM THU CELINE CLOSET =====");
    }

    @Override
    public void executionFinished(TestIdentifier test, TestExecutionResult kq) {
        if (!test.isTest() || kq.getStatus() == TestExecutionResult.Status.ABORTED) return;  // bo qua test khong duoc chon
        if (kq.getStatus() == TestExecutionResult.Status.SUCCESSFUL) {
            pass++;
            System.out.println("[PASS] " + test.getDisplayName());
        } else {
            fail++;
            dsFail.add(test.getDisplayName());
            String lyDo = kq.getThrowable().map(Throwable::getMessage).orElse("");
            System.out.println("[FAIL] " + test.getDisplayName() + " -> " + lyDo.split("\\R")[0]);
        }
    }

    @Override
    public void testPlanExecutionFinished(TestPlan plan) {   // chay xong tat ca -> in 1 dong tong ket
        System.out.println("\n===== TONG KET: " + (pass + fail) + " test | Pass " + pass + " | Fail " + fail + " =====");
        for (String t : dsFail) System.out.println("  - FAIL: " + t);
        System.out.println("Bao cao HTML: reports/ExtentReport.html | Anh chup: screenshots/pass, screenshots/fail");
    }
}
