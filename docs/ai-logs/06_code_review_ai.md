# Nhật Ký Ứng Dụng AI Số 06: AI Code Review & Tối Ưu Hóa Mã Nguồn Kiểm Thử

- **Sinh viên thực hiện:** Vòng Kiệt (`TV00514` – Lớp `SD21307`)
- **Repository cá nhân:** [SOF309_SD21307_TV00514_VongKiet](https://github.com/vongkiet114/SOF309_SD21307_TV00514_VongKiet/tree/main)
- **Môn học:** SOF309 - Kiểm thử nâng cao cùng AI
- **Giảng viên hướng dẫn:** ThS. Trần Quang Bình (binhtq7 - Thầy Mười Giáo)

---

## 1. Ngữ Cảnh & Mục Tiêu (Context & Objective)

- **Giai đoạn thực hiện:** **Tuần 6 (07/12 – 10/12/2026)** – Trọng tâm kỹ thuật **Y6**: Hoàn thiện chất lượng mã nguồn kiểm thử chuẩn Senior QA Engineer thông qua quy trình **AI Code Review**, loại bỏ code trùng lặp (DRY), tối ưu hiệu năng chờ đợi của Selenium (`WebDriverWait`) và hoàn tất bộ 6 hồ sơ minh chứng AI để đạt điểm tối đa (Điểm A).
- **Phạm vi Review:** Toàn bộ tầng Page Object (`BasePage`, `DashboardPage`, `LoginPage`, `SinhVienPage`), tầng điều phối WebDriver (`DriverManager`), bộ lắng nghe sự kiện (`TestListener`) và các kịch bản TestNG (`LoginTest`, `SinhVienCrudTest`).

---

## 2. Câu Lệnh Prompt Đã Gửi Cho AI (Prompt)

```text
Đóng vai Principal QA Architect. Hãy review toàn bộ mã nguồn Selenium Page Object Model và TestNG trong thư mục src/test/java/com/poly/sof309/ui/ của tôi (gồm DriverManager.java, BasePage.java, DashboardPage.java, LoginPage.java, SinhVienPage.java, TestListener.java, LoginTest.java, SinhVienCrudTest.java).

Hãy kiểm tra theo 4 tiêu chí:
1. Hiệu năng & Đồng bộ (WebDriverWait): Có chỗ nào gây chờ thừa timeout 10s một cách vô lý không?
2. Tương thích môi trường CI/Headless: Khi chạy ở local có độ trễ demo 3s để quan sát, nhưng khi chạy CI/Headless có bị lãng phí thời gian sleep không?
3. Nguyên tắc DRY (Don't Repeat Yourself): Có đoạn Thread.sleep hay xử lý ngoại lệ nào đang bị lặp lại ở nhiều file Test không?
4. An toàn Null (Null Safety): Có rủi ro NullPointerException nào trong TestListener khi ghi log test fail không?

Chỉ ra từng vấn đề cụ thể và viết code tối ưu lại.
```

---

## 3. Kết Quả Phân Tích & Đề Xuất Từ AI (Raw Review Findings)

AI đã phát hiện **4 điểm nghẽn kỹ thuật** trong mã nguồn UI Test hiện tại:

### 🔍 Vấn đề 1: Chờ tuần tự 2 điều kiện URL gây trễ tối đa 10 giây ở `DashboardPage.isLoaded()`
* **Hiện trạng (`DashboardPage.java`):**
  ```java
  public boolean isLoaded() {
      return waitForUrlContains("/dashboard") || waitForUrlContains("/admin");
  }
  ```
* **Phân tích:** Nếu hệ thống điều hướng tài khoản Admin thẳng vào `/admin`, hàm `waitForUrlContains("/dashboard")` sẽ bị kẹt chờ hết 10 giây timeout rồi mới trả về `false`, sau đó mới chạy sang vế `|| waitForUrlContains("/admin")`.
* **Đề xuất:** Viết hàm `waitForAnyUrlContains(String... urlParts)` trong `BasePage` sử dụng `ExpectedConditions.or(...)` để theo dõi đồng thời mọi URL đích trong cùng một chu kỳ chờ.

### 🔍 Vấn đề 2: Kiểm tra thứ tự điều kiện lỗi chưa tối ưu trong `SinhVienCrudTest`
* **Hiện trạng (`SinhVienCrudTest.java`):**
  ```java
  boolean hasError = sinhVienPage.waitForUrlContains("error")
          || !errorMsg.isEmpty()
          || DriverManager.getDriver().getCurrentUrl().contains("error");
  ```
* **Phân tích:** Khi server trả về form kèm thông báo lỗi `.bao-loi` (không đổi URL sang `?error`), `waitForUrlContains("error")` sẽ bị chờ đủ 10 giây trước khi kiểm tra `!errorMsg.isEmpty()`.
* **Đề xuất:** Kiểm tra `!errorMsg.isEmpty()` và `getCurrentUrl().contains("error")` trước (chi phí 0ms), chỉ fallback sang `waitForUrlContains("error")` khi chưa thấy ngay.

### 🔍 Vấn đề 3: Lặp lại `Thread.sleep` và gây chậm trên môi trường CI/Headless
* **Hiện trạng:** `BasePage.pause(millis)` luôn gọi `Thread.sleep`, đồng thời `LoginTest.tearDown()` và `SinhVienCrudTest.tearDownClass()` tự viết lặp lại khối `try { Thread.sleep(3000); } catch (InterruptedException ignored) {}`.
* **Phân tích:** Trên máy local, dừng 3 giây giúp người kiểm thử quan sát trực quan từng thao tác. Tuy nhiên, khi chạy tự động trên GitHub Actions (`CI=true`) hoặc chế độ `-Dheadless=true`, việc ngủ cứng làm tăng thời gian chạy pipeline một cách vô ích.
* **Đề xuất:** Tập trung logic vào `DriverManager.isCiOrHeadless()` và `DriverManager.pauseForDemo(long millis)` để tự động bỏ qua độ trễ khi chạy CI/Headless, vẫn giữ nguyên hiệu ứng quan sát chậm 3 giây trên giao diện trình duyệt máy local.

### 🔍 Vấn đề 4: Tiềm ẩn `NullPointerException` trong `TestListener.onTestFailure`
* **Hiện trạng (`TestListener.java`):**
  ```java
  System.err.println("  [FAIL]: " + result.getMethod().getMethodName() + " - Lỗi: " + result.getThrowable().getMessage());
  ```
* **Phân tích:** Trong một số trường hợp timeout ở tầng cấu hình TestNG, `result.getThrowable()` có thể trả về `null`, làm sập listener trước khi kịp chụp ảnh màn hình lỗi.
* **Đề xuất:** Kiểm tra null an toàn (`result.getThrowable() != null ? result.getThrowable().getMessage() : "Unknown error"`).

---

## 4. Thay Đổi Hoàn Thiện Sau Khi Sinh Viên Áp Dụng Review (Before & After)

Sinh viên đã tiến hành refactor đồng bộ 6 file trong gói `com.poly.sof309.ui`:

1. **[DriverManager.java](../../src/test/java/com/poly/sof309/ui/drivers/DriverManager.java):**
   - Tách hàm `isCiOrHeadless()` và bổ sung `pauseForDemo(long millis)` tự động bỏ qua sleep trên môi trường CI/Headless.
2. **[BasePage.java](../../src/test/java/com/poly/sof309/ui/pages/BasePage.java):**
   - Bổ sung `waitForAnyUrlContains(String... urlParts)` sử dụng `ExpectedConditions.or(...)`.
   - Ủy quyền `pause(long millis)` về `DriverManager.pauseForDemo(millis)`.
3. **[DashboardPage.java](../../src/test/java/com/poly/sof309/ui/pages/DashboardPage.java):**
   - Tối ưu `isLoaded()` thành `return waitForAnyUrlContains("/dashboard", "/admin");`.
4. **[LoginTest.java](../../src/test/java/com/poly/sof309/ui/tests/LoginTest.java) & [SinhVienCrudTest.java](../../src/test/java/com/poly/sof309/ui/tests/SinhVienCrudTest.java):**
   - Loại bỏ hoàn toàn khối `try { Thread.sleep(3000); } catch ...` trùng lặp, thay bằng `DriverManager.pauseForDemo(3000)`.
   - Đảo thứ tự kiểm tra lỗi nhanh trong `testThemSinhVienTuoiDuoi16ThatBai()` để loại bỏ 10s chờ timeout thừa.
5. **[TestListener.java](../../src/test/java/com/poly/sof309/ui/listeners/TestListener.java):**
   - Bảo vệ null-safe cho `result.getThrowable()` trước khi ghi log và gọi `captureScreenshot(...)`.

---

## 5. Kiểm Chứng Sau Refactor

Sau khi hoàn tất refactor, sinh viên chạy lại lệnh biên dịch và kiểm thử Maven:
- Lệnh thực thi: `mvn test -o`
- Kết quả: **100% Pass (`Failures: 0, Errors: 0`), `BUILD SUCCESS`**.
- Toàn bộ 6 tài liệu minh chứng AI trong `docs/ai-logs/` (`01` đến `06`) đã hoàn tất đầy đủ phục vụ bảo vệ Assignment.
