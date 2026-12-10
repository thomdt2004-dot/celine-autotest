package celine.base;

import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.LifecycleMethodExecutionExceptionHandler;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.opentest4j.AssertionFailedError;

/**
 * Extension dung chung cho MOI test JUnit (tu dong bat qua junit-platform.properties):
 *  1) Chon TC: chi chay cac TC co ma trong BaseTest.CHAY_TC (hoac -Dtc=...), TC khac -> Skipped.
 *  2) Error = 0: loi script (timeout, khong tim thay phan tu, web chua bat...) -> doi thanh Failure kem ly do.
 */
public class KiemSoatTest implements ExecutionCondition, TestExecutionExceptionHandler, LifecycleMethodExecutionExceptionHandler {

    @Override
    public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext ctx) {
        String ma = ctx.getTestMethod().map(m -> m.getName().split("_")[0]).orElse(null);
        if (ma == null || duocChon(ma)) return ConditionEvaluationResult.enabled("duoc chon");
        return ConditionEvaluationResult.disabled("khong nam trong danh sach TC duoc chon");
    }

    /** Danh sach ma duoc chon: BaseTest.CHAY_TC, neu de trong thi lay -Dtc=... ; rong = chay tat ca. */
    static String danhSach() { return BaseTest.CHAY_TC.isBlank() ? System.getProperty("tc", "") : BaseTest.CHAY_TC; }

    /** Ma TC (vd "TC02", "UT5", "NG01") co duoc chon khong. Chap nhan "TC2" = "TC02" (so so theo gia tri). */
    public static boolean duocChon(String ma) {
        String chon = danhSach();
        if (chon.isBlank()) return true;
        for (String tc : chon.split("[,; ]+"))
            if (!tc.isBlank() && chuan(tc).equals(chuan(ma))) return true;
        return false;
    }

    /** "tc2" -> "TC2", "TC002" -> "TC2" */
    static String chuan(String ma) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("([A-Za-z]+)0*(\\d+)").matcher(ma.trim());
        return m.matches() ? m.group(1).toUpperCase() + m.group(2) : ma.trim().toUpperCase();
    }

    /** Dang chon chay rieng mot so TC (CHAY_TC hoac -Dtc khong rong). */
    public static boolean dangLoc() { return !danhSach().isBlank(); }

    static void doiThanhFail(Throwable t) throws Throwable {
        if (t instanceof AssertionError) throw t;
        String msg = String.valueOf(t.getMessage()).split("\\R")[0];
        throw new AssertionFailedError("Khong thuc hien duoc buoc kiem thu: " + t.getClass().getSimpleName() + " - " + msg, t);
    }

    @Override
    public void handleTestExecutionException(ExtensionContext c, Throwable t) throws Throwable { doiThanhFail(t); }

    @Override
    public void handleBeforeEachMethodExecutionException(ExtensionContext c, Throwable t) throws Throwable { doiThanhFail(t); }

    @Override
    public void handleAfterEachMethodExecutionException(ExtensionContext c, Throwable t) throws Throwable { doiThanhFail(t); }

    @Override
    public void handleBeforeAllMethodExecutionException(ExtensionContext c, Throwable t) throws Throwable { doiThanhFail(t); }

    @Override
    public void handleAfterAllMethodExecutionException(ExtensionContext c, Throwable t) throws Throwable { doiThanhFail(t); }
}
