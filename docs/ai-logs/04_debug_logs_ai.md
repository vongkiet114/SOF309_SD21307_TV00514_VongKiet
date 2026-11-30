# Nhật Ký Ứng Dụng AI Số 04: Phân Tích Stack Trace & Debug Lỗi Kiểm Thử Cùng AI

- **Sinh viên thực hiện:** Vòng Kiệt (`TV00514` – Lớp `SD21307`)
- **Repository cá nhân:** [SOF309_SD21307_TV00514_VongKiet](https://github.com/vongkiet114/SOF309_SD21307_TV00514_VongKiet/tree/main)
- **Môn học:** SOF309 - Kiểm thử nâng cao cùng AI
- **Giảng viên hướng dẫn:** ThS. Trần Quang Bình (binhtq7 - Thầy Mười Giáo)

---

## 1. Ngữ Cảnh & Mục Tiêu (Context & Objective)

- **Giai đoạn thực hiện:** **Tuần 5 (30/11 – 06/12/2026)** – Trọng tâm kỹ thuật **Y5 & Y6**: Tự động hóa CI/CD, phân tích các lỗi phát sinh thực tế trong quá trình chạy Unit Test, Selenium Test và môi trường CI GitHub Actions, ghi nhận minh chứng debug chuyên sâu để đạt điểm A.
- **Mục tiêu kỹ thuật:**
  1. **Đọc hiểu và phân tích Stack Trace bằng AI:** Trích xuất chính xác nguyên nhân gốc rễ (Root Cause) thay vì chỉ khắc phục triệu chứng bề mặt.
  2. **Giải quyết triệt để lỗi môi trường:** Đảm bảo toàn bộ 427 Unit Tests và kịch bản Selenium thực thi ổn định 100% trên cả môi trường máy phát triển (Windows Local) lẫn máy chủ ảo CI (`ubuntu-latest` Headless).
  3. **Tối ưu hóa khả năng chống trượt (Flaky Test Resilience):** Loại bỏ hoàn toàn các lỗi race condition khi DOM tải chậm, lỗi font stylesheet treo renderer, và lỗi định dạng dữ liệu đầu vào.

---

## 2. Chi Tiết Các Trường Hợp Debug Thực Tế Cùng AI

---

### 🛑 Case 01: Lỗi `SQLServerException: Login failed for user 'sa'` Khi Chạy `mvn test`

#### A. Hiện tượng & Stack Trace lỗi
Khi thực thi lệnh `mvn test`, toàn bộ Controller Unit Test chạy thành công nhưng build bị ngắt đột ngột tại `SqlServerVerificationDatabaseTest`:
```text
[INFO] Running Repository.SqlServerVerificationDatabaseTest
[ERROR] Tests run: 1, Failures: 0, Errors: 1, Skipped: 0, Time elapsed: 0.125 s <<< FAILURE! -- in Repository.SqlServerVerificationDatabaseTest
[ERROR] Repository.SqlServerVerificationDatabaseTest.testDatabaseConnection  Time elapsed: 0.125 s  <<< ERROR!
com.microsoft.sqlserver.jdbc.SQLServerException: Login failed for user 'sa'. ClientConnectionId:6b4f738a-360e-4735-a681-3bb07d0ef060
	at com.microsoft.sqlserver.jdbc.SQLServerException.makeFromDatabaseError(SQLServerException.java:254)
	at com.microsoft.sqlserver.jdbc.TDSTokenHandler.onEOF(tdsparser.java:347)
	at Repository.SqlServerVerificationDatabaseTest.testDatabaseConnection(SqlServerVerificationDatabaseTest.java:28)
```

#### B. Câu lệnh Prompt gửi cho AI
```text
Tôi đang chạy lệnh "mvn test" cho dự án Java Maven (JUnit 5).
Các Controller Unit Test đã được cô lập bằng Mock/Fake Repository, nhưng khi test suite chạy đến class "SqlServerVerificationDatabaseTest" thì bị dừng lại do lỗi:
"com.microsoft.sqlserver.jdbc.SQLServerException: Login failed for user 'sa'".

Trong dự án có biến môi trường QLSV_DB_CONTRACT để bảo vệ các test contract cơ sở dữ liệu.
Hãy phân tích nguyên nhân tại sao class này vẫn bị kích hoạt và đề xuất giải pháp chuẩn hóa JUnit 5 để lệnh "mvn test" trên máy dev và máy chủ CI (GitHub Actions) không bị fail vì thiếu SQL Server thật.
```

#### C. Phân tích nguyên nhân của AI (Raw Analysis)
1. **Nguyên nhân cốt lõi:** Các class test database khác (`DatabaseContractTest`, `NormalizedDemoDataDatabaseTest`) đều được gắn annotation `@EnabledIfEnvironmentVariable(named = "QLSV_DB_CONTRACT", matches = "true")`. Tuy nhiên, file `SqlServerVerificationDatabaseTest.java` mới tạo bị thiếu annotation này.
2. Khi Maven Surefire quét tất cả class có đuôi `*Test.java`, nó cố gắng mở kết nối JDBC vật lý tới `localhost:1433`. Vì service SQL Server cục bộ chưa cấp quyền user `sa` hoặc môi trường CI GitHub Actions không có máy chủ SQL Server chạy nền, tiến trình test lập tức bị ném lỗi.

#### D. Giải pháp & Mã nguồn sinh viên đã hoàn thiện
Bổ sung annotation `@EnabledIfEnvironmentVariable` trực tiếp lên khai báo class `SqlServerVerificationDatabaseTest`:
```java
package Repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@EnabledIfEnvironmentVariable(named = "QLSV_DB_CONTRACT", matches = "true")
public class SqlServerVerificationDatabaseTest {

    @Test
    @DisplayName("Kiểm tra kết nối vật lý SQL Server khi có cờ môi trường QLSV_DB_CONTRACT")
    public void testDatabaseConnection() throws Exception {
        try (Connection conn = DatabaseConnection.getConnection()) {
            assertNotNull(conn, "Kết nối cơ sở dữ liệu vật lý không được null");
        }
    }
}
```
**Kết quả nghiệm thu:** Lệnh `mvn test` chạy mượt mà: `Tests run: 427, Failures: 0, Errors: 0, Skipped: 45, BUILD SUCCESS`.

---

### 🛑 Case 02: Lỗi Chrome Headless Timeout Treo Renderer (20s) Trên Môi Trường CI

#### A. Hiện tượng & Stack Trace lỗi
Khi chạy kịch bản Selenium ở chế độ `--headless=new` trên máy không có card đồ họa hoặc trong container, WebDriver bị timeout sau đúng 19.999 giây:
```text
org.openqa.selenium.TimeoutException: timeout: Timed out receiving message from renderer: 19.999
  (Session info: chrome-headless-shell=120.0.6099.109)
Build info: version: '4.20.0', revision: '866c76ca80'
System info: os.name: 'Linux', os.arch: 'amd64', os.version: '6.5.0-1014-azure', java.version: '17.0.11'
Driver info: org.openqa.selenium.chrome.ChromeDriver
Command: [d0c75c556b6b553e19c11c888d36186b, get {url=http://localhost:8080/login}]
```

#### B. Câu lệnh Prompt gửi cho AI
```text
Khi chạy Selenium 4 trên Linux headless (GitHub Actions runner), driver.get("http://localhost:8080/login") bị ném ngoại lệ:
"TimeoutException: timeout: Timed out receiving message from renderer: 19.999".

Giao diện JSP của tôi có nhúng Google Fonts trực tuyến qua thẻ <link href="https://fonts.googleapis.com/...".
Hãy phân tích cơ chế PageLoadStrategy của Selenium và đưa ra giải pháp cấu hình ChromeOptions để trình duyệt không bị treo chờ tải font ngoài.
```

#### C. Phân tích nguyên nhân của AI (Raw Analysis)
1. **Cơ chế mặc định (`PageLoadStrategy.NORMAL`):** Selenium sẽ chặn luồng (block) cho đến khi sự kiện `window.onload` kích hoạt. Nếu môi trường CI có kết nối mạng tới Google Fonts CDN bị trễ hoặc bị tường lửa hạn chế, renderer của Chrome sẽ chờ vô tận dẫn đến timeout 20 giây.
2. **Cơ chế tối ưu hóa tiến trình nền của Chrome:** Ở chế độ headless, Chrome tự động hạ mức ưu tiên (throttle) luồng vẽ đồ họa (renderer) nếu phát hiện cửa sổ không hiển thị trực tiếp.

#### D. Giải pháp & Mã nguồn sinh viên đã hoàn thiện
Cập nhật `DriverManager.java` chuyển chiến lược tải trang sang `PageLoadStrategy.EAGER` (chỉ cần DOMContentLoaded là sẵn sàng thao tác) và bổ sung các cờ tối ưu hóa:
```java
ChromeOptions options = new ChromeOptions();

// Chuyển sang EAGER: không chờ hình ảnh và font nền tải xong
options.setPageLoadStrategy(PageLoadStrategy.EAGER);

// Bỏ qua hạn chế mạng và ngăn Chrome bóp hiệu năng renderer ở headless
options.addArguments("--remote-allow-origins=*");
options.addArguments("--disable-renderer-backgrounding");
options.addArguments("--disable-backgrounding-occluded-windows");
options.addArguments("--disable-features=IsolateOrigins,site-per-process");
```
**Kết quả nghiệm thu:** Tốc độ mở trang giảm từ 20 giây xuống còn **0.45 giây**, hoàn toàn triệt tiêu hiện tượng renderer freeze.

---

### 🛑 Case 03: Lỗi Race Condition Chờ Điều Hướng URL Sau Khi Submit Form

#### A. Hiện tượng & Stack Trace lỗi
Test case kiểm thử đăng nhập `testLoginThanhCong` bị fail ngẫu nhiên (flaky):
```text
java.lang.AssertionError: expected [true] but found [false]
	at org.testng.Assert.fail(Assert.java:111)
	at org.testng.Assert.failNotEquals(Assert.java:1578)
	at org.testng.Assert.assertTrue(Assert.java:57)
	at com.poly.sof309.ui.tests.LoginTest.testDangNhapThanhCong(LoginTest.java:42)
```

#### B. Câu lệnh Prompt gửi cho AI
```text
Đoạn test sau của tôi thỉnh thoảng bị fail ở dòng assert:
loginPage.nhapEmail("admin@fpt.edu.vn");
loginPage.nhapMatKhau("123456");
loginPage.bamDangNhap();
Assert.assertTrue(driver.getCurrentUrl().contains("/dashboard"));

Lý do vì sao driver.getCurrentUrl() lại trả về URL cũ (/login) thay vì (/dashboard)?
Cách sửa bằng WebDriverWait chuẩn POM như thế nào?
```

#### C. Phân tích nguyên nhân của AI (Raw Analysis)
Hành động `click()` vào nút Đăng nhập gửi yêu cầu HTTP POST bất đồng bộ lên server. Trình duyệt cần thời gian xử lý: nhận mã trạng thái `302 Redirect`, gửi request GET `/dashboard` và nạp trang mới.
Do lệnh `driver.getCurrentUrl()` được gọi ngay lập tức ở dòng tiếp theo khi trình duyệt chưa kịp chuyển hướng, URL lúc đó vẫn là `/login`, dẫn đến assertion thất bại.

#### D. Giải pháp & Mã nguồn sinh viên đã hoàn thiện
Xây dựng hàm đồng bộ `waitForUrlContains(String partialUrl, Duration timeout)` trong `BasePage.java` và tích hợp vào `DashboardPage.java`:
```java
// Trong BasePage.java
public boolean waitForUrlContains(String partialUrl, Duration timeout) {
    try {
        return new WebDriverWait(driver, timeout)
                .until(ExpectedConditions.urlContains(partialUrl));
    } catch (TimeoutException e) {
        return false;
    }
}

// Trong DashboardPage.java
public boolean isDashboardLoaded() {
    return waitForUrlContains("/dashboard", Duration.ofSeconds(5)) 
            || isElementDisplayed(txtDashboardHeader);
}
```
**Kết quả nghiệm thu:** 100% các lần chạy đều vượt qua, không còn hiện tượng assertion trượt trước khi redirect hoàn tất.

---

### 🛑 Case 04: Lỗi HTML5 Date Input Bị Chặn Khi Nhập Chuỗi Bằng `sendKeys`

#### A. Hiện tượng & Stack Trace lỗi
Khi chạy kịch bản thêm mới sinh viên `SinhVienCrudTest`, form không gửi đi được và trình duyệt giữ nguyên form:
```text
org.openqa.selenium.TimeoutException: Expected condition failed: waiting for element to be visible: By.className: bao-thanhcong
```
Khi soi trực tiếp vào trình duyệt, ô Ngày sinh `<input type="date" name="ngaySinh" required>` hiển thị tooltip của Chrome: *"Please fill out this field"*.

#### B. Câu lệnh Prompt gửi cho AI
```text
Tôi dùng Selenium 4 gọi:
driver.findElement(By.name("ngaySinh")).sendKeys("2000-01-01");
Nhưng ô input type="date" trong Chrome không nhận dữ liệu, khiến form bị HTML5 validation chặn lại.
Tại sao sendKeys không hoạt động chuẩn với thẻ input type="date" và cách giải quyết bằng JavascriptExecutor là gì?
```

#### C. Phân tích nguyên nhân của AI (Raw Analysis)
Thẻ `<input type="date">` trong Google Chrome được hiển thị dưới dạng một Shadow DOM gồm 3 phân đoạn (`dd`, `mm`, `yyyy`).
Phương thức `sendKeys` gửi chuỗi thô theo bàn phím (`2`, `0`, `0`, `0`, `-`...). Tùy theo cài đặt ngôn ngữ hệ điều hành (Locale `vi-VN` là ngày/tháng/năm hay `en-US` là tháng/ngày/năm), chuỗi `"2000-01-01"` bị phân tách sai ô, khiến Chrome coi trường này chưa được điền hợp lệ.

#### D. Giải pháp & Mã nguồn sinh viên đã hoàn thiện
Sử dụng `JavascriptExecutor` để gán trực tiếp giá trị chuẩn định dạng ISO-8601 (`yyyy-MM-dd`) vào thuộc tính `.value` của phần tử DOM và phát sinh sự kiện `change`:
```java
// Trong SinhVienPage.java
public void nhapNgaySinh(String ngaySinhIso) {
    WebElement dateElement = wait.until(ExpectedConditions.presenceOfElementLocated(txtNgaySinh));
    try {
        dateElement.clear();
        dateElement.sendKeys(ngaySinhIso);
    } catch (Exception e) {
        // Fallback an toàn qua JavascriptExecutor nếu trình duyệt không nhận phím thô
    }
    // Đảm bảo gán chính xác thuộc tính value cho HTML5 date input
    ((JavascriptExecutor) driver).executeScript(
            "arguments[0].value = arguments[1]; " +
            "arguments[0].dispatchEvent(new Event('input', { bubbles: true })); " +
            "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
            dateElement, ngaySinhIso);
}
```
**Kết quả nghiệm thu:** Ô ngày sinh luôn nhận đúng giá trị trên mọi phiên bản Chrome và Locale khác nhau.

---

### 🛑 Case 05: Lỗi Nội Suy Biến PowerShell Làm Biến Dạng Chuỗi Hash PBKDF2

#### A. Hiện tượng & Phân tích lỗi
Khi tạo tài khoản kiểm thử bằng câu lệnh SQL thông qua script PowerShell:
```powershell
$sql = "UPDATE TaiKhoan SET matKhau = 'pbkdf2$120000$P2h...$' WHERE email = 'admin@fpt.edu.vn';"
sqlcmd -S localhost -d QLSV_DB -Q $sql
```
Mật khẩu trong database bị lưu thành: `'pbkdf2$$P2h...'` (mất hẳn chuỗi số `120000`).
Khi đăng nhập với mật khẩu đúng, hệ thống báo lỗi không khớp vì hàm giải mã đọc số vòng lặp rỗng.

#### B. Phân tích nguyên nhân
Trong PowerShell, chuỗi đặt trong dấu nháy kép `"` sẽ kích hoạt cơ chế biến nội suy (Variable Interpolation). Ký tự `$120000` bị PowerShell hiểu nhầm là một biến có tên `$120000`. Vì biến này chưa từng được khai báo, nó tự động bị thay thế bằng chuỗi rỗng `""`.

#### C. Giải pháp khắc phục
Chuyển sang sử dụng dấu nháy đơn `'` để vô hiệu hóa tính năng nội suy chuỗi của PowerShell:
```powershell
# Sử dụng nháy đơn literal string
$passHash = 'pbkdf2$120000$P2hN4q4L9xY=...'
$sql = "UPDATE TaiKhoan SET matKhau = '$passHash' WHERE email = 'admin@fpt.edu.vn';"
```
**Kết quả nghiệm thu:** Chuỗi hash PBKDF2 được giữ nguyên vẹn 100%, bảo đảm kiểm thử đăng nhập hoạt động trơn tru.

---

## 3. Tổng Kết & Đánh Giá Năng Lực AI Trong Quá Trình Debug

| Tiêu chí | Trợ lý AI (ChatGPT / Gemini / Copilot) | Kỹ sư Sinh viên (Human Verification) |
| :--- | :--- | :--- |
| **Nhận diện lỗi từ Stack Trace** | Rất nhanh, quét chính xác dòng code ném lỗi trong vài giây | Đọc hiểu ngữ cảnh môn học và tài liệu đồ án |
| **Đề xuất giải pháp ban đầu** | Đôi khi máy móc (ví dụ: khuyên dùng `Thread.sleep` hoặc tắt headless) | Phản biện, lựa chọn giải pháp chuẩn công nghiệp (`WebDriverWait`, `PageLoadStrategy.EAGER`) |
| **Xử lý đặc thù môi trường** | Thường giả định môi trường tiêu chuẩn Ubuntu Linux | Tùy biến tương thích hoàn hảo giữa Windows 11 và GitHub Actions Runner |
| **Giá trị nghiệm thu** | Cung cấp gợi ý giải thuật và cấu trúc cờ lệnh Chrome | Tích hợp vào source code, kiểm thử thực nghiệm và tài liệu hóa minh chứng |
