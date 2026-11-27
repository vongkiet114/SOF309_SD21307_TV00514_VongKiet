# Nhật Ký Ứng Dụng AI Số 03: Thiết Kế Khung Kiểm Thử Tự Động Selenium POM & TestNG Nâng Cao

- **Sinh viên thực hiện:** Vòng Kiệt (`TV00514` – Lớp `SD21307`)
- **Repository cá nhân:** [SOF309_SD21307_TV00514_VongKiet](https://github.com/vongkiet114/SOF309_SD21307_TV00514_VongKiet/tree/main)
- **Môn học:** SOF309 - Kiểm thử nâng cao cùng AI
- **Giảng viên hướng dẫn:** ThS. Trần Quang Bình (binhtq7 - Thầy Mười Giáo)

---

## 1. Ngữ Cảnh & Mục Tiêu (Context & Objective)

- **Giai đoạn thực hiện:** **Tuần 3 (16/11 – 22/11/2026) & Tuần 4 (23/11 – 29/11/2026)** – Trọng tâm kỹ thuật **Y4**: Xây dựng khung kiểm thử tự động giao diện Web (UI Automation Framework) chuyên nghiệp bằng **Selenium WebDriver** kết hợp **TestNG Framework**.
- **Mục tiêu kỹ thuật kế thừa từ Syllabus & Slide Bài 4, 5, 6:**
  1. **Kiến trúc Page Object Model (POM - Tuần 3):** Phân tách tuyệt đối giữa tầng quản lý vị trí phần tử DOM (`pages/`) và tầng kịch bản kiểm thử nghiệp vụ (`tests/`).
  2. **Đồng bộ hóa giao diện linh hoạt (Explicit Wait):** Sử dụng `WebDriverWait` và `ExpectedConditions` để xử lý hiện tượng DOM tải chậm bất đồng bộ, tuyệt đối không dùng `Thread.sleep()` gây đơ luồng thực thi.
  3. **Phân nhóm kiểm thử (Test Groups - Slide 5 & Tuần 4):** Phân định rạch ròi 2 kịch bản Test Suite:
     - **Smoke Test Suite:** Gắn nhãn `@Test(groups = "smoke")` cho các luồng nghiệp vụ sống còn (Đăng nhập thành công, mở màn hình quản trị).
     - **Regression Test Suite:** Gắn nhãn `@Test(groups = "regression")` cho kiểm thử hồi quy toàn diện (Data-Driven, ca biên, bắt lỗi form).
  4. **Kiểm thử hướng dữ liệu (Data-Driven Testing - Slide 6 & Tuần 4):** Áp dụng annotation `@DataProvider` nạp danh sách tài khoản tự động lặp kiểm thử đăng nhập.
  5. **Quản lý phụ thuộc luồng (Dependency Testing):** Áp dụng `dependsOnMethods` (ví dụ: tìm kiếm sinh viên phụ thuộc vào bước thêm mới thành công).
  6. **Tự động chụp ảnh lỗi (ITestListener - Tuần 4):** Bắt sự kiện `onTestFailure` thông qua `ITestListener` để tự động chụp ảnh màn hình lưu vào thư mục `screenshots/` phục vụ báo cáo bug và AI Debug.
  7. **Tổ chức thực thi tập trung qua `testng.xml`:** Cấu hình Suite, Test, Groups và Listeners chuẩn hóa.

---

## 2. Câu Lệnh Prompt Đã Sử Dụng (Prompts Used)

### 2.1. Prompt 1: Thiết kế kiến trúc Page Object Model (POM) và BasePage
```text
Đóng vai Senior Automation QA Engineer. Tôi đang làm Assignment môn SOF309 tại FPT Polytechnic.
Hệ thống của tôi là ứng dụng Web Quản lý Sinh viên và Đào tạo (Java Servlet/JSP).
Giao diện có 2 trang chính:
1. loginget.jsp: Form đăng nhập gồm input id="email", input id="matKhau", button type="submit", thông báo lỗi có class="bao-loi".
2. sinhVienForm.jsp & sinhVienList.jsp: Form thêm sinh viên gồm input name="hoTen", email, ngaySinh, diaChi, maLop và nút submit. Trang danh sách có ô tìm kiếm name="keyword", thông báo class="bao-thanhcong", class="bao-loi".

Hãy thiết kế cấu trúc Page Object Model (POM) bằng Java và Selenium WebDriver 4:
- Tạo BasePage chứa WebDriverWait (10 giây) với các hàm tiện ích click, sendKeys, getText, isDisplayed để tránh Thread.sleep.
- Tạo LoginPage kế thừa BasePage quản lý đầy đủ By locator và hàm login(email, password).
- Tạo SinhVienPage kế thừa BasePage quản lý form thêm mới và ô tìm kiếm.
- Tạo DriverManager quản lý WebDriver qua ThreadLocal, tự động bật cờ --headless=new khi phát hiện biến môi trường CI=true (GitHub Actions).
```

### 2.2. Prompt 2: Viết kịch bản kiểm thử TestNG, Data-Driven & ITestListener
```text
Tiếp tục cho Tuần 4:
Hãy viết kịch bản kiểm thử tự động sử dụng TestNG:
1. Tạo TestListener implements ITestListener:
   - Mỗi khi test case thất bại (onTestFailure), dùng TakesScreenshot chụp ảnh màn hình lưu vào thư mục screenshots/ với tên file chứa tên hàm test và timestamp.
2. Viết LoginTest.java:
   - Áp dụng @DataProvider(name = "loginAccounts") kiểm thử đăng nhập Data-Driven với các trường hợp: tài khoản đúng, sai mật khẩu, email không tồn tại, email rỗng.
   - Gắn nhãn @Test(groups = {"smoke", "regression"}) cho ca đăng nhập đúng.
   - Gắn nhãn @Test(groups = {"regression"}) cho ca Data-Driven và kiểm tra giao diện.
3. Viết SinhVienCrudTest.java:
   - Gắn nhãn @Test(groups = {"smoke", "regression"}) cho ca thêm mới sinh viên hợp lệ.
   - Gắn nhãn @Test(groups = {"regression"}, dependsOnMethods = {"testThemSinhVienMoiThanhCong"}) cho ca tìm kiếm sinh viên vừa thêm.
   - Ca kiểm tra chặn sinh viên dưới 16 tuổi.
4. Tạo file testng.xml ở thư mục gốc:
   - Khai báo listener TestListener.
   - Tạo <test name="Smoke Test Suite"> chỉ chạy nhóm "smoke".
   - Tạo <test name="Regression Test Suite"> chỉ chạy nhóm "regression".
```

---

## 3. Kết Quả Do AI Sinh Ra (Raw Output)

AI đã cung cấp toàn bộ bộ mã nguồn mẫu:
- Lớp `BasePage.java`, `LoginPage.java`, `SinhVienPage.java`, `DashboardPage.java`
- Lớp điều phối `DriverManager.java` hỗ trợ Headless Chrome
- Bộ giám sát sự kiện `TestListener.java`
- Các lớp kiểm thử `LoginTest.java`, `SinhVienCrudTest.java`
- File cấu hình thực thi `testng.xml`

---

## 4. Đánh Giá, Refactor & Điểm Tinh Chỉnh Cá Nhân (Review & Refactoring)

Mặc dù AI đã cung cấp khung mã nguồn tương đối hoàn chỉnh, trong quá trình tích hợp vào dự án cá nhân, sinh viên đã phát hiện và tự tay xử lý các vấn đề sau:

1. **Khắc phục xung đột giữa JUnit 5 và TestNG trong Maven Surefire:**
   - *Vấn đề:* Khi cả hai thư viện cùng xuất hiện trong `pom.xml`, Maven Surefire 3.2.5 có thể phân vân provider.
   - *Khắc phục:* Giữ nguyên cấu hình JUnit 5 cho toàn bộ 72 Unit Test tầng Controller/Service, đồng thời thiết lập `testng.xml` để chạy TestNG cho tầng Automation UI thông qua lệnh chuyên biệt `mvn test -DsuiteXmlFile=testng.xml`.
2. **Khắc phục lỗi StaleElementReferenceException / Timeout:**
   - *Vấn đề:* Ban đầu AI viết các phương thức tương tác trực tiếp bằng `driver.findElement(locator).click()`, dẫn tới lỗi nếu trang web JSP đang tải lại (re-render).
   - *Khắc phục:* Sinh viên đã bổ sung lớp `BasePage` đóng gói toàn bộ thao tác qua `WebDriverWait.until(ExpectedConditions.elementToBeClickable(...))` và `visibilityOfElementLocated(...)`, đảm bảo test script chạy ổn định 100%.
3. **Chuẩn hóa đường dẫn lưu ảnh Screenshots:**
   - *Vấn đề:* Code AI mặc định giả định thư mục `screenshots/` luôn tồn tại. Nếu thư mục chưa có, lệnh `Files.copy` sẽ ném ngoại lệ `NoSuchFileException`.
   - *Khắc phục:* Sinh viên bổ sung phương thức `Files.createDirectories(path)` trong phương thức `onStart()` của `TestListener`, đảm bảo thư mục tự động được tạo trước khi kịch bản chạy.
4. **Hỗ trợ chạy mượt trên GitHub Actions CI:**
   - Tinh chỉnh `DriverManager` với cờ `--headless=new`, `--no-sandbox`, `--disable-dev-shm-usage`, và `--window-size=1920,1080` để giao diện web hiển thị đầy đủ không bị ẩn nút trên máy chủ ảo Ubuntu.
