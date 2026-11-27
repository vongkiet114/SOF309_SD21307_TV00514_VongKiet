package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * =========================================================================
 * [Y4] MẪU PAGE OBJECT MODEL (POM) CHO TRANG ĐĂNG NHẬP
 * Sinh viên: Vòng Kiệt - MSSV: TV00514 - Lớp: SD21307
 * Quản lý Locator chuẩn hóa theo đúng view loginget.jsp của dự án
 * =========================================================================
 */
public class LoginPage extends BasePage {

    // 1. Định nghĩa các Locator chuẩn xác theo src/main/webapp/loginget.jsp
    private final By txtEmail = By.id("email");
    private final By txtPassword = By.id("matKhau");
    private final By btnLogin = By.xpath("//button[@type='submit']");
    private final By lblErrorMessage = By.cssSelector(".bao-loi");
    private final By lblHeaderGreeting = By.xpath("//h2[contains(text(),'Xin chào!')]");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    // 2. Các hành động nghiệp vụ
    public void enterEmail(String email) {
        sendKeys(txtEmail, email);
        pause(1000);
    }

    public void enterPassword(String password) {
        sendKeys(txtPassword, password);
        pause(1000);
    }

    public void clickLogin() {
        click(btnLogin);
        pause(3000); // Dừng lại 3 giây để người dùng quan sát kết quả
    }

    public void login(String email, String password) {
        enterEmail(email);
        enterPassword(password);
        clickLogin();
    }

    public String getErrorMessage() {
        return isDisplayed(lblErrorMessage) ? getText(lblErrorMessage) : "";
    }

    public boolean isLoaded() {
        return isDisplayed(lblHeaderGreeting) && isDisplayed(btnLogin);
    }
}
