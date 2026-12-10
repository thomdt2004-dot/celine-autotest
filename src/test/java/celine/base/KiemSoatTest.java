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
        String chon = BaseTest.CHAY_TC.isBlank() ? System.getProperty("tc", "") : BaseTest.CHAY_TC;
        String ma = ctx.getTestMethod().map(m -> m.getName().split("_")[0].toUpperCase()).orElse(null);
        if (ma == null || chon.isBlank()) return ConditionEvaluationResult.enabled("chay tat ca");
        for (String tc : chon.toUpperCase().split("[,; ]+"))
            if (tc.equals(ma)) return ConditionEvaluationResult.enabled("duoc chon");
        return ConditionEvaluationResult.disabled("khong nam trong danh sach TC duoc chon");
    }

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
