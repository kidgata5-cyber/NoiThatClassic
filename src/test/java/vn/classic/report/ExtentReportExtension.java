package vn.classic.report;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ExtensionContext.Namespace;
import org.junit.jupiter.api.extension.ExtensionContext.Store.CloseableResource;
import org.junit.jupiter.api.extension.TestWatcher;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Ghi kết quả từng test vào Extent Report (target/extent-report/index.html).
 * Extension này được JUnit tự nạp cho mọi lớp test (xem junit-platform.properties và META-INF/services),
 * nên không cần sửa các file test hiện có.
 */
public class ExtentReportExtension implements BeforeAllCallback, TestWatcher {

    private static final Namespace NAMESPACE = Namespace.create(ExtentReportExtension.class);
    private static final String REPORT_FILE = "target/extent-report/index.html";

    /** Tạo báo cáo một lần cho cả lần chạy; JUnit tự gọi close() khi chạy xong để ghi file. */
    private static class Report implements CloseableResource {
        final ExtentReports extent = new ExtentReports();

        Report() {
            try {
                Files.createDirectories(Path.of(REPORT_FILE).getParent());
            } catch (Exception e) {
                throw new IllegalStateException("Không tạo được thư mục báo cáo", e);
            }
            ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_FILE);
            spark.config().setDocumentTitle("NoiThatClassic - Extent Report");
            spark.config().setReportName("Báo cáo kiểm thử tự động NoiThatClassic");
            spark.config().setEncoding("UTF-8");
            extent.attachReporter(spark);
            extent.setSystemInfo("Dự án", "NoiThatClassic");
            extent.setSystemInfo("Nhóm test (groups)", System.getProperty("groups", "tất cả"));
            extent.setSystemInfo("Java", System.getProperty("java.version"));
        }

        @Override
        public void close() {
            extent.flush();
        }
    }

    @Override
    public void beforeAll(ExtensionContext context) {
        report(context);
    }

    private static ExtentReports report(ExtensionContext context) {
        return context.getRoot().getStore(NAMESPACE)
            .getOrComputeIfAbsent("report", key -> new Report(), Report.class).extent;
    }

    /** Tạo một dòng trong báo cáo cho test vừa chạy xong, kèm nhóm (tag) và tên lớp test. */
    private static ExtentTest newTest(ExtensionContext context) {
        // Test có tham số: ghép tên test gốc (có mã TC) với tên từng lần chạy.
        String prefix = context.getParent()
            .filter(parent -> parent.getTestMethod().isPresent())
            .map(parent -> parent.getDisplayName() + " — ")
            .orElse("");
        ExtentTest test = report(context).createTest(prefix + context.getDisplayName());
        test.assignCategory(context.getRequiredTestClass().getSimpleName());
        if (!context.getTags().isEmpty()) {
            test.assignCategory(context.getTags().toArray(new String[0]));
        }
        return test;
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        newTest(context).pass("Đạt");
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        newTest(context).fail(cause);
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        newTest(context).skip("Bị hủy giữa chừng: " + cause.getMessage());
    }

    @Override
    public void testDisabled(ExtensionContext context, Optional<String> reason) {
        newTest(context).skip("Bị bỏ qua: " + reason.orElse("không rõ lý do"));
    }
}
