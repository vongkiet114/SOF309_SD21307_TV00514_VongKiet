package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * =========================================================================
 * [Y4] PAGE OBJECT MODEL CHO BẢNG ĐIỀU KHIỂN (DASHBOARD)
 * Sinh viên: Vòng Kiệt - MSSV: TV00514 - Lớp: SD21307
 * =========================================================================
 */
public class DashboardPage extends BasePage {

    private final By lblWelcome = By.xpath("//h1 | //h2[contains(@class,'tieu-de')]");
    private final By mnuSinhVien = By.xpath("//a[contains(@href, '/admin/sinhvien')]");
    private final By mnuMonHoc = By.xpath("//a[contains(@href, '/admin/monhoc')]");
    private final By btnLogout = By.xpath("//a[contains(@href, '/logout')]");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    public boolean isLoaded() {
        return waitForUrlContains("/dashboard") || waitForUrlContains("/admin");
    }

    public void navigateToSinhVien() {
        click(mnuSinhVien);
    }

    public void navigateToMonHoc() {
        click(mnuMonHoc);
    }

    public void logout() {
        click(btnLogout);
    }
}
