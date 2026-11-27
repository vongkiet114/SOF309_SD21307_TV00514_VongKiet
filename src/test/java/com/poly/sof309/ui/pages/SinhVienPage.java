package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/**
 * =========================================================================
 * [Y4] PAGE OBJECT MODEL CHO QUẢN LÝ SINH VIÊN (ADMIN/SINHVIEN)
 * Sinh viên: Vòng Kiệt - MSSV: TV00514 - Lớp: SD21307
 * Tương ứng với sinhVienList.jsp và sinhVienForm.jsp
 * =========================================================================
 */
public class SinhVienPage extends BasePage {

    // 1. Locators trên trang danh sách (sinhVienList.jsp)
    private final By btnThemSinhVien = By.xpath("//a[contains(@href, 'action=add')]");
    private final By txtKeyword = By.name("keyword");
    private final By btnTimKiem = By.xpath("//button[@type='submit' or contains(text(),'Tìm')]");
    private final By lblSuccessMessage = By.cssSelector(".bao-thanhcong");
    private final By lblErrorMessage = By.cssSelector(".bao-loi");
    private final By tblRows = By.xpath("//table//tbody//tr");

    // 2. Locators trên form thêm/sửa sinh viên (sinhVienForm.jsp)
    private final By txtHoTen = By.name("hoTen");
    private final By txtEmail = By.name("email");
    private final By slcGioiTinh = By.name("gioiTinh");
    private final By txtNgaySinh = By.name("ngaySinh");
    private final By txtDiaChi = By.name("diaChi");
    private final By slcMaLop = By.name("maLop");
    private final By btnSubmitForm = By.xpath("//button[@type='submit']");

    public SinhVienPage(WebDriver driver) {
        super(driver);
    }

    // Hành động trên trang danh sách
    public void clickThemSinhVien() {
        click(btnThemSinhVien);
    }

    public void search(String keyword) {
        sendKeys(txtKeyword, keyword);
        pause(1000);
        click(btnTimKiem);
        waitForUrlContains("keyword=");
        pause(3000); // Dừng lại 3 giây để quan sát kết quả tìm kiếm
    }

    public String getSuccessMessage() {
        return isDisplayed(lblSuccessMessage) ? getText(lblSuccessMessage) : "";
    }

    public String getErrorMessage() {
        return isDisplayed(lblErrorMessage) ? getText(lblErrorMessage) : "";
    }

    public int getResultRowCount() {
        try {
            List<WebElement> rows = driver.findElements(tblRows);
            return rows.size();
        } catch (Exception e) {
            return 0;
        }
    }

    // Hành động điền form thêm sinh viên
    public void fillForm(String hoTen, String email, String gioiTinh, String ngaySinh, String diaChi, String maLop) {
        sendKeys(txtHoTen, hoTen);
        pause(800);
        if (isDisplayed(txtEmail) && driver.findElement(txtEmail).isEnabled()) {
            sendKeys(txtEmail, email);
            pause(800);
        }
        if (gioiTinh != null && isDisplayed(slcGioiTinh)) {
            Select select = new Select(waitForVisible(slcGioiTinh));
            try {
                select.selectByValue(gioiTinh);
            } catch (Exception e) {
                select.selectByIndex(0);
            }
            pause(800);
        }
        if (ngaySinh != null) {
            WebElement el = waitForVisible(txtNgaySinh);
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].value = arguments[1];", el, ngaySinh);
            pause(800);
        }
        if (diaChi != null) {
            sendKeys(txtDiaChi, diaChi);
            pause(800);
        }
        if (maLop != null && isDisplayed(slcMaLop)) {
            Select select = new Select(waitForVisible(slcMaLop));
            select.selectByValue(maLop);
            pause(800);
        }
    }

    public void submitForm() {
        click(btnSubmitForm);
        pause(3000); // Dừng lại 3 giây để quan sát màn hình sau khi submit form
    }

    public void createStudent(String hoTen, String email, String gioiTinh, String ngaySinh, String diaChi, String maLop) {
        fillForm(hoTen, email, gioiTinh, ngaySinh, diaChi, maLop);
        submitForm();
    }
}
