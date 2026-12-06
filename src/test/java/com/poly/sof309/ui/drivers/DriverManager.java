package com.poly.sof309.ui.drivers;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

/**
 * =========================================================================
 * [Y4] QUẢN LÝ VÒNG ĐỜI WEBDRIVER TẬP TRUNG (DRIVER MANAGER)
 * Sinh viên: Vòng Kiệt - MSSV: TV00514 - Lớp: SD21307
 * Tự động cấu hình chế độ Headless khi chạy trên GitHub Actions (CI)
 * =========================================================================
 */
public class DriverManager {

    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    public static boolean isCiOrHeadless() {
        return Boolean.parseBoolean(System.getenv("CI"))
                || Boolean.getBoolean("headless")
                || "true".equalsIgnoreCase(System.getProperty("headless"));
    }

    /**
     * Tạm dừng quan sát trực quan trên máy local; tự động bỏ qua khi chạy trên CI/Headless.
     */
    public static void pauseForDemo(long millis) {
        if (millis <= 0 || isCiOrHeadless()) {
            return;
        }
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static synchronized void initDriver() {
        if (driverThreadLocal.get() == null) {
            ChromeOptions options = new ChromeOptions();

            // Tự động bật headless trên máy chủ CI GitHub Actions hoặc khi truyền tham số -Dheadless=true
            boolean isCi = isCiOrHeadless();

            if (isCi) {
                options.addArguments("--headless=new");
                options.addArguments("--no-sandbox");
                options.addArguments("--disable-dev-shm-usage");
                options.addArguments("--disable-gpu");
                options.addArguments("--window-size=1920,1080");
            }

            options.setPageLoadStrategy(org.openqa.selenium.PageLoadStrategy.EAGER);
            options.addArguments("--remote-allow-origins=*");
            options.addArguments("--disable-features=IsolateOrigins,site-per-process");
            options.addArguments("--disable-renderer-backgrounding");
            options.addArguments("--disable-backgrounding-occluded-windows");

            WebDriver driver = new ChromeDriver(options);
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
            if (!isCi) {
                driver.manage().window().maximize();
            }

            driverThreadLocal.set(driver);
        }
    }

    public static WebDriver getDriver() {
        return driverThreadLocal.get();
    }

    public static synchronized void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                driverThreadLocal.remove();
            }
        }
    }
}
