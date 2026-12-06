package com.poly.sof309.ui.pages;

import com.poly.sof309.ui.drivers.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Arrays;

/**
 * =========================================================================
 * [Y4] BASE PAGE - LỚP CƠ SỞ CHO PAGE OBJECT MODEL
 * Sinh viên: Vòng Kiệt - MSSV: TV00514 - Lớp: SD21307
 * Quản lý WebDriver và các thao tác đồng bộ WebDriverWait (tránh Thread.sleep)
 * =========================================================================
 */
public abstract class BasePage {
    protected WebDriver driver;
    protected WebDriverWait wait;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    protected WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected void click(By locator) {
        waitForClickable(locator).click();
    }

    protected void sendKeys(By locator, String text) {
        WebElement el = waitForVisible(locator);
        el.clear();
        if (text != null) {
            el.sendKeys(text);
        }
    }

    protected String getText(By locator) {
        return waitForVisible(locator).getText().trim();
    }

    public boolean waitForUrlContains(String text) {
        try {
            return wait.until(ExpectedConditions.urlContains(text));
        } catch (Exception e) {
            return false;
        }
    }

    public boolean waitForAnyUrlContains(String... urlParts) {
        try {
            ExpectedCondition<?>[] conditions = Arrays.stream(urlParts)
                    .map(ExpectedConditions::urlContains)
                    .toArray(ExpectedCondition[]::new);
            return wait.until(ExpectedConditions.or(conditions));
        } catch (Exception e) {
            return false;
        }
    }

    public void pause(long millis) {
        DriverManager.pauseForDemo(millis);
    }

    protected boolean isDisplayed(By locator) {
        try {
            return waitForVisible(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
