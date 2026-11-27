package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.drivers.DriverManager;
import com.poly.sof309.ui.pages.DashboardPage;
import com.poly.sof309.ui.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * =========================================================================
 * [Y4] KỊCH BẢN KIỂM THỬ GIAO DIỆN ĐĂNG NHẬP VỚI TESTNG & SELENIUM POM
 * Sinh viên: Vòng Kiệt - MSSV: TV00514 - Lớp: SD21307
 * Áp dụng:
 * - Test Groups: "smoke" (ca kiểm thử khói then chốt), "regression" (hồi quy toàn diện)
 * - Data-Driven Testing: @DataProvider nạp danh sách tài khoản tự động
 * =========================================================================
 */
public class LoginTest {

    private LoginPage loginPage;
    private DashboardPage dashboardPage;
    private final String BASE_URL = System.getProperty("app.url", "http://localhost:8080/login");

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DriverManager.initDriver();
        loginPage = new LoginPage(DriverManager.getDriver());
        dashboardPage = new DashboardPage(DriverManager.getDriver());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        try {
            Thread.sleep(3000); // Dừng lại 3 giây để người dùng quan sát kết quả trước khi đóng browser
        } catch (InterruptedException ignored) {}
        DriverManager.quitDriver();
    }

    // =====================================================================
    // 1. SMOKE TEST: ĐĂNG NHẬP THÀNH CÔNG (CRITICAL PATH)
    // =====================================================================

    @Test(groups = {"smoke", "regression"}, description = "TC_AUTH_01: Đăng nhập thành công với tài khoản quản trị viên")
    public void testLoginSuccess() {
        DriverManager.getDriver().get(BASE_URL);
        
        loginPage.login("admin@fpt.edu.vn", "123456");

        Assert.assertTrue(dashboardPage.isLoaded(),
                "Sau khi đăng nhập thành công phải điều hướng vào khu vực quản trị hoặc dashboard");
    }

    // =====================================================================
    // 2. DATA-DRIVEN TESTING: KIỂM THỬ ĐĂNG NHẬP NHIỀU TÀI KHOẢN QUA @DataProvider
    // =====================================================================

    @DataProvider(name = "loginAccounts")
    public Object[][] getLoginData() {
        return new Object[][]{
                {"admin@fpt.edu.vn", "123456", true},
                {"admin@fpt.edu.vn", "SaiMatKhau@999", false},
                {"khongtontai@fpt.edu.vn", "123456", false},
                {"", "123456", false}
        };
    }

    @Test(dataProvider = "loginAccounts", groups = {"regression"}, description = "TC_AUTH_02: Kiểm thử đăng nhập Data-Driven với nhiều bộ dữ liệu")
    public void testLoginDataDriven(String email, String password, boolean expectedSuccess) {
        DriverManager.getDriver().get(BASE_URL);

        loginPage.login(email, password);

        if (expectedSuccess) {
            Assert.assertTrue(dashboardPage.isLoaded(),
                    "Tài khoản hợp lệ phải đăng nhập thành công");
        } else {
            // Khi đăng nhập thất bại, hệ thống ở lại trang login hoặc hiển thị thông báo lỗi
            Assert.assertTrue(loginPage.waitForUrlContains("/login") || !loginPage.getErrorMessage().isEmpty(),
                    "Đăng nhập sai phải ở lại trang login hoặc hiển thị thông báo lỗi");
        }
    }

    // =====================================================================
    // 3. REGRESSION TEST: KIỂM TRA FORM ĐĂNG NHẬP ĐẦY ĐỦ CÁC ELEMENT
    // =====================================================================

    @Test(groups = {"regression"}, description = "Kiểm tra trang đăng nhập hiển thị đầy đủ tiêu đề và form nhập liệu")
    public void testLoginPageUIElements() {
        DriverManager.getDriver().get(BASE_URL);
        Assert.assertTrue(loginPage.isLoaded(), "Trang login phải hiển thị đầy đủ tiêu đề Xin chào và nút Đăng nhập");
    }
}
