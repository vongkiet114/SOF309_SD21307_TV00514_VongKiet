package com.poly.sof309.ui.listeners;

import com.poly.sof309.ui.drivers.DriverManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * =========================================================================
 * [Y4] TEST LISTENER - TỰ ĐỘNG BẮT SỰ KIỆN VÀ CHỤP ẢNH MÀN HÌNH KHI TEST FAIL
 * Kế thừa kỹ thuật Lab 8 (SOF309): ITestListener & TakesScreenshot
 * Sinh viên: Vòng Kiệt - MSSV: TV00514 - Lớp: SD21307
 * =========================================================================
 */
public class TestListener implements ITestListener {

    private static final String SCREENSHOT_DIR = "screenshots";

    @Override
    public void onStart(ITestContext context) {
        System.out.println(">>> [BẮT ĐẦU TEST SUITE]: " + context.getName());
        try {
            Path path = Paths.get(SCREENSHOT_DIR);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
        } catch (IOException e) {
            System.err.println("Không thể tạo thư mục " + SCREENSHOT_DIR + ": " + e.getMessage());
        }
    }

    @Override
    public void onTestStart(ITestResult result) {
        System.out.println("  -> [CHẠY TEST CASE]: " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        System.out.println("  [PASS]: " + result.getMethod().getMethodName() + " (" + (result.getEndMillis() - result.getStartMillis()) + "ms)");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String errorMessage = result.getThrowable() != null ? result.getThrowable().getMessage() : "Unknown error";
        System.err.println("  [FAIL]: " + result.getMethod().getMethodName() + " - Lỗi: " + errorMessage);
        captureScreenshot(result.getMethod().getMethodName());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        System.out.println("  [SKIPPED]: " + result.getMethod().getMethodName());
    }

    @Override
    public void onFinish(ITestContext context) {
        System.out.println("<<< [KẾT THÚC TEST SUITE]: " + context.getName());
    }

    /**
     * Chụp ảnh màn hình lưu vào thư mục screenshots/
     */
    private void captureScreenshot(String testMethodName) {
        WebDriver driver = DriverManager.getDriver();
        if (driver instanceof TakesScreenshot) {
            try {
                TakesScreenshot ts = (TakesScreenshot) driver;
                File src = ts.getScreenshotAs(OutputType.FILE);

                String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
                Path destPath = Paths.get(SCREENSHOT_DIR, testMethodName + "_" + timestamp + ".png");

                Files.copy(src.toPath(), destPath);
                System.out.println("  📸 [ĐÃ LƯU ẢNH LỖI]: " + destPath.toAbsolutePath());
            } catch (Exception e) {
                System.err.println("Không thể chụp ảnh màn hình: " + e.getMessage());
            }
        }
    }
}
