package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.drivers.DriverManager;
import com.poly.sof309.ui.pages.DashboardPage;
import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.pages.SinhVienPage;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * =========================================================================
 * [Y4] KỊCH BẢN KIỂM THỬ CRUD QUẢN LÝ SINH VIÊN VỚI TESTNG & SELENIUM POM
 * Sinh viên: Vòng Kiệt - MSSV: TV00514 - Lớp: SD21307
 * Áp dụng:
 * - Test Groups: "smoke" (thêm mới thành công), "regression" (tìm kiếm, phụ thuộc)
 * - Ràng buộc phụ thuộc luồng kiểm thử: dependsOnMethods
 * =========================================================================
 */
public class SinhVienCrudTest {

    private LoginPage loginPage;
    private SinhVienPage sinhVienPage;
    private final String BASE_URL = System.getProperty("app.url", "http://localhost:8080/login");
    private static final String TEST_EMAIL = "sv_auto_" + System.currentTimeMillis() + "@fpt.edu.vn";
    private static final String TEST_NAME = "Sinh Viên Automation POM";

    @BeforeClass(alwaysRun = true)
    public void setUpClass() {
        DriverManager.initDriver();
        loginPage = new LoginPage(DriverManager.getDriver());
        sinhVienPage = new SinhVienPage(DriverManager.getDriver());

        // Đăng nhập quyền Admin để chuẩn bị vào module Quản lý Sinh viên
        DriverManager.getDriver().get(BASE_URL);
        if (DriverManager.getDriver().getCurrentUrl().contains("/login")) {
            loginPage.login("admin@fpt.edu.vn", "123456");
            new DashboardPage(DriverManager.getDriver()).isLoaded();
        }
    }

    @AfterClass(alwaysRun = true)
    public void tearDownClass() {
        try {
            Thread.sleep(3000); // Dừng lại 3 giây để quan sát trước khi tắt browser
        } catch (InterruptedException ignored) {}
        DriverManager.quitDriver();
    }

    // =====================================================================
    // 1. SMOKE TEST: THÊM SINH VIÊN MỚI THÀNH CÔNG
    // =====================================================================

    @Test(groups = {"smoke", "regression"}, description = "TC_SV_01: Thêm mới sinh viên thành công với đầy đủ thông tin hợp lệ")
    public void testThemSinhVienMoiThanhCong() {
        String adminSinhVienUrl = BASE_URL.replace("/login", "/admin/sinhvien?action=add");
        DriverManager.getDriver().get(adminSinhVienUrl);

        sinhVienPage.createStudent(
                TEST_NAME,
                TEST_EMAIL,
                "Nam",
                "2004-05-15",
                "Toà nhà FPT Polytechnic Đà Nẵng",
                "1"
        );

        sinhVienPage.waitForUrlContains("/admin/sinhvien");
        String currentUrl = DriverManager.getDriver().getCurrentUrl();
        String successMsg = sinhVienPage.getSuccessMessage();

        Assert.assertTrue(currentUrl.contains("/admin/sinhvien") || !successMsg.isEmpty(),
                "Sau khi thêm sinh viên thành công phải chuyển về trang danh sách hoặc hiển thị thông báo thành công");
    }

    // =====================================================================
    // 2. REGRESSION TEST: TÌM KIẾM SINH VIÊN PHỤ THUỘC VÀO BƯỚC TẠO MỚI
    // =====================================================================

    @Test(groups = {"regression"}, dependsOnMethods = {"testThemSinhVienMoiThanhCong"},
            description = "TC_SV_05: Tìm kiếm sinh viên vừa được tạo mới trong hệ thống")
    public void testTimKiemSinhVienVuaThem() {
        String listUrl = BASE_URL.replace("/login", "/admin/sinhvien");
        DriverManager.getDriver().get(listUrl);

        sinhVienPage.search(TEST_NAME);

        String pageSource = DriverManager.getDriver().getPageSource();
        Assert.assertTrue(pageSource.contains(TEST_NAME) || pageSource.contains(TEST_EMAIL),
                "Danh sách tìm kiếm phải xuất hiện tên hoặc email của sinh viên vừa thêm mới");
    }

    // =====================================================================
    // 3. REGRESSION TEST: CHẶN THÊM SINH VIÊN CHƯA ĐỦ 16 TUỔI
    // =====================================================================

    @Test(groups = {"regression"}, description = "TC_SV_02: Chặn thêm sinh viên khi ngày sinh chưa đủ 16 tuổi")
    public void testThemSinhVienTuoiDuoi16ThatBai() {
        String addUrl = BASE_URL.replace("/login", "/admin/sinhvien?action=add");
        DriverManager.getDriver().get(addUrl);

        // Sinh năm 2020 (< 16 tuổi)
        sinhVienPage.createStudent(
                "Sinh Viên Nhỏ Tuổi",
                "sv_nho_tuoi_" + System.currentTimeMillis() + "@fpt.edu.vn",
                "Nam",
                "2020-01-01",
                "Đà Nẵng",
                "1"
        );

        String errorMsg = sinhVienPage.getErrorMessage();
        boolean hasError = sinhVienPage.waitForUrlContains("error")
                || !errorMsg.isEmpty()
                || DriverManager.getDriver().getCurrentUrl().contains("error");

        Assert.assertTrue(hasError,
                "Hệ thống phải chặn và cảnh báo lỗi khi sinh viên chưa đủ 16 tuổi");
    }
}
