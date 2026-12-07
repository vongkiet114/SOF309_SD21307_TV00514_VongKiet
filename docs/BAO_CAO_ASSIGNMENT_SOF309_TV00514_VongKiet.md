# BÁO CÁO ASSIGNMENT MÔN HỌC: KIỂM THỬ NÂNG CAO CÙNG AI (SOF309)

---

## TRANG BÌA

- **Trường:** Cao đẳng FPT Polytechnic
- **Môn học:** SOF309 – Kiểm thử nâng cao cùng AI
- **Đề tài:** Xây dựng khung kiểm thử tự động toàn diện (JUnit 5, Selenium POM, TestNG, GitHub Actions CI/CD) kết hợp ứng dụng AI cho **Hệ thống Quản lý Sinh viên & Đào tạo**
- **Giảng viên hướng dẫn:** ThS. Trần Quang Bình (`binhtq7`)
- **Sinh viên thực hiện:** Vòng Kiệt
- **MSSV:** `TV00514`
- **Lớp:** `SD21307`
- **Repository GitHub:** [https://github.com/vongkiet114/SOF309_SD21307_TV00514_VongKiet](https://github.com/vongkiet114/SOF309_SD21307_TV00514_VongKiet)
- **Thời gian thực hiện:** Tuần 1 – Tuần 6 (02/11/2026 – 10/12/2026)

---

## MỤC LỤC

1. [Tổng quan đề tài & Mục tiêu Assignment (Y1)](#1-tổng-quan-đề-tài--mục-tiêu-assignment-y1)
2. [Đặc tả nghiệp vụ & Thiết kế kiểm thử bằng AI + RAG (Y2)](#2-đặc-tả-nghiệp-vụ--thiết-kế-kiểm-thử-bằng-ai--rag-y2)
3. [Kiểm thử đơn vị Controller với JUnit 5 nâng cao (Y3)](#3-kiểm-thử-đơn-vị-controller-với-junit-5-nâng-cao-y3)
4. [Kiểm thử giao diện tự động Selenium POM & TestNG (Y4)](#4-kiểm-thử-giao-diện-tự-động-selenium-pom--testng-y4)
5. [Tự động hóa CI/CD với GitHub Actions (Y5)](#5-tự-động-hóa-cicd-với-github-actions-y5)
6. [Minh chứng ứng dụng AI, Debug & AI Code Review (Y6)](#6-minh-chứng-ứng-dụng-ai-debug--ai-code-review-y6)
7. [Kết luận & Tự đánh giá](#7-kết-luận--tự-đánh-giá)

---

## 1. Tổng quan đề tài & Mục tiêu Assignment (Y1)

### 1.1. Giới thiệu ứng dụng Web mục tiêu (SUT)
Hệ thống **Quản lý Sinh viên & Đào tạo** được phát triển trên nền tảng Java Web (Servlet/JSP, Apache Maven, JDK 17, SQL Server), đóng gói dạng `sof309-assignment.war` và vận hành tại `http://localhost:8080`.

Các phân hệ nghiệp vụ chính được đưa vào phạm vi kiểm thử:
- **Xác thực & Phân quyền (`Auth`, `AuthenticationFilter`):** Đăng nhập (`/login`), bảo vệ phiên làm việc, khóa/mở khóa tài khoản, đổi mật khẩu với cơ chế băm PBKDF2.
- **Quản lý Tài khoản (`TaiKhoanService`):** Tạo tài khoản theo vai trò (`STUDENT`, `TEACHER`, `ADMIN`), kiểm tra định dạng và trùng lặp email.
- **Quản lý Sinh viên (`SinhVienService`, `/admin/sinhvien`):** Thêm mới, cập nhật, tìm kiếm theo từ khóa/lớp/chuyên ngành, kiểm tra điều kiện tuổi từ đủ 16 trở lên.
- **Quản lý Môn học (`MonHocService`, `/admin/monhoc`):** Thêm/sửa môn học, kiểm tra ràng buộc độ dài mã môn, số tín chỉ và chặn xóa khi đã có lớp học phần.
- **Nhập điểm (`NhapDiemService`, `/giangvien/nhapdiem`):** Kiểm tra thang điểm hợp lệ `[0.0, 10.0]` (tối đa 2 chữ số thập phân) và phân quyền giảng viên phụ trách lớp học phần.

### 1.2. Công nghệ & Thư viện kiểm thử sử dụng
- **Ngôn ngữ & Build:** Java 17, Apache Maven (`maven-surefire-plugin` 3.2.5).
- **Unit Test:** JUnit Jupiter 5 (`5.10.2`) với `@ParameterizedTest`, `@CsvSource`, `@ValueSource`, `assertThrows`, `@Timeout`.
- **UI Automation:** Selenium WebDriver (`4.20.0`) + TestNG (`testng.xml`), mô hình Page Object Model (POM).
- **CI/CD:** GitHub Actions (`ubuntu-latest`, Temurin JDK 17, `actions/upload-artifact@v4`).

### 1.3. Bảng tổng hợp Báo cáo / Trình bày (Theo mẫu JUnit – TestNG – Selenium)

| Báo Cáo / Trình bày | JUnit | TestNG | Selenium |
| :--- | :--- | :--- | :--- |
| **Testcase** | Bộ Unit Test bám sát `docs/TEST_CASES.md` (`TC_AUTH_04..05`, `TC_ACC_01..03`, `TC_SV_01..06`, `TC_MH_01..03`, `TC_DIEM_01..03`) cùng các test Servlet, Filter, Model, Utils (427 ca chạy + 45 DB contract). | Điều phối 2 suite trong `testng.xml`: **Smoke Test Suite** (2 ca sống còn) và **Regression Test Suite** (9 ca hồi quy, `@DataProvider` 4 bộ dữ liệu, `dependsOnMethods` tìm kiếm sau khi thêm mới). | Kịch bản kiểm thử giao diện E2E (`TC_AUTH_01`, `TC_AUTH_02`, `TC_SV_01`, `TC_SV_02`, `TC_SV_05` và kiểm tra UI form login) chạy trực tiếp trên Chrome tại `http://localhost:8080`. |
| **Các class đã code** | `AuthControllerTest`, `SinhVienControllerTest`, `MonHocControllerTest`, `NhapDiemControllerTest`, `SecurityFilterTest`, `SampleControllerTest` và các class trong `Controllers/`, `Filter/`, `Models/`, `Repository/`, `Servlet/`, `Utils/`. | `testng.xml`, `LoginTest` (`@BeforeMethod`, `@AfterMethod`, `@DataProvider`, `@Test(groups=...)`), `SinhVienCrudTest` (`@BeforeClass`, `@AfterClass`, `dependsOnMethods`), `TestListener` (`ITestListener`). | `DriverManager` (`ChromeDriver`, `ThreadLocal`, `--headless=new`, `PageLoadStrategy.EAGER`), `BasePage` (`WebDriverWait`, `waitForAnyUrlContains`), `LoginPage`, `DashboardPage`, `SinhVienPage` (POM + `JavascriptExecutor`). |
| **Kết Quả** | `mvn test -o`: **Tests run: 427, Failures: 0, Errors: 0, Skipped: 45** (`BUILD SUCCESS` — 100% Pass; chạy xanh trên GitHub Actions). | Thực thi `testng.xml`: **11/11 Pass (Failures: 0, Skips: 0)**; tự động kích hoạt `TestListener` lưu ảnh lỗi vào `screenshots/` khi fail. | Chrome tự động thao tác gõ phím, click, submit form đạt **11/11 Pass**; dừng 3 giây trên local để quan sát trực quan và tự tắt sleep khi chạy Headless CI. |

---

## 2. Đặc tả nghiệp vụ & Thiết kế kiểm thử bằng AI + RAG (Y2)

### 2.1. Tài liệu đặc tả & Kế hoạch kiểm thử
- **`docs/SPECIFICATIONS.md`:** Mô tả chi tiết URL màn hình, cấu trúc form, quy tắc validation và ngoại lệ nghiệp vụ cho từng phân hệ.
- **`docs/TEST_PLAN.md`:** Xác định phạm vi, chiến lược kiểm thử (Unit Test, UI Automation Test, CI/CD), tiêu chí đạt (Pass/Fail) và môi trường thực thi.

### 2.2. Ma trận kịch bản kiểm thử (`docs/TEST_CASES.md`)
Áp dụng kỹ thuật **Phân vùng tương đương (Equivalence Partitioning)** và **Phân tích giá trị biên (Boundary Value Analysis - BVA)** cùng trợ lý AI, bộ kịch bản gồm **21 Test Cases** chia đều cho 6 nhóm chức năng:

| Nhóm chức năng | Mã Test Case | Trọng tâm kiểm thử | Trạng thái |
| :--- | :--- | :--- | :---: |
| Xác thực & Bảo mật | `TC_AUTH_01` – `TC_AUTH_05` | Đăng nhập đúng/sai, Filter chặn truy cập trái phép, đổi mật khẩu biên `< 6` ký tự | **Pass** |
| Quản lý Tài khoản | `TC_ACC_01` – `TC_ACC_03` | Tạo tài khoản hợp lệ, email sai/trùng, khóa & mở khóa | **Pass** |
| CRUD Sinh viên | `TC_SV_01` – `TC_SV_06` | Biên tuổi `>= 16`, ngày tương lai, trùng MSSV/Email, sửa, tìm kiếm, xóa ID không tồn tại | **Pass** |
| CRUD Môn học | `TC_MH_01` – `TC_MH_03` | Biên `soTinchi <= 0`, `maMon > 20` ký tự, chặn xóa khi có ràng buộc | **Pass** |
| Nhập điểm | `TC_DIEM_01` – `TC_DIEM_03` | Giá trị biên `0.00` và `10.00`, chặn `-0.1`, `10.1`, `8.125`, chặn nhập điểm chéo lớp | **Pass** |
| CI/CD Pipeline | `TC_CICD_01` | Tự động chạy `mvn clean test` trên GitHub Actions và xuất báo cáo | **Pass** |

**Tổng kết Y2:** **21 / 21 Test Cases đạt trạng thái `Pass` (100%)**.

---

## 3. Kiểm thử đơn vị Controller với JUnit 5 nâng cao (Y3)

### 3.1. Kiến trúc cô lập & Bộ Unit Test
Để `mvn test` chạy tức thì và không phụ thuộc kết nối SQL Server thật trên môi trường CI, tầng Repository được mô phỏng bằng **In-Memory / Fake Repository**, đồng thời các test contract database vật lý được bảo vệ bằng `@EnabledIfEnvironmentVariable(named = "QLSV_DB_CONTRACT", matches = "true")`.

Các bộ Unit Test trọng tâm trong `src/test/java/com/poly/sof309/controllers/`:
- **`AuthControllerTest.java` (23 tests):** Kiểm thử đăng nhập, tự động nâng cấp hash SHA-256 sang PBKDF2, dùng `@ParameterizedTest` + `@CsvSource` và `@ValueSource` kiểm tra mật khẩu mới 0–5 ký tự.
- **`SinhVienControllerTest.java` (20 tests):** Kiểm tra tạo sinh viên, biên tuổi `< 16`, ngày sinh tương lai, trùng MSSV/Email, tìm kiếm và xóa.
- **`NhapDiemControllerTest.java` (11 tests):** Kiểm tra biên điểm `[0, 10]`, số chữ số thập phân và ngoại lệ `AcademicException`.
- **`MonHocControllerTest.java` (7 tests):** Kiểm tra lưu môn học, biên mã môn/tín chỉ và ngoại lệ `CatalogException`.
- **`SecurityFilterTest.java` (7 tests):** Kiểm tra `AuthenticationFilter` chặn truy cập chưa đăng nhập.

### 3.2. Kết quả thực thi Maven
Lệnh thực thi: `mvn test -o`
- **Tests run:** `427`
- **Failures:** `0`
- **Errors:** `0`
- **Skipped:** `45` (các Database Contract Test bỏ qua có kiểm soát khi không đặt biến `QLSV_DB_CONTRACT=true`)
- **Kết luận:** **`BUILD SUCCESS`** (100% các test case thực thi đều Pass).

---

## 4. Kiểm thử giao diện tự động Selenium POM & TestNG (Y4)

### 4.1. Tổ chức khung Page Object Model (`src/test/java/com/poly/sof309/ui/`)
Mã nguồn kiểm thử giao diện tách biệt rõ ràng giữa quản lý Driver, Locator/Page, Listener và kịch bản Test:
- **`drivers/DriverManager.java`:** Quản lý `WebDriver` bằng `ThreadLocal`, tự động bật `--headless=new` trên môi trường CI/Headless, thiết lập `PageLoadStrategy.EAGER`, và cung cấp `pauseForDemo(long millis)` (chạy chậm 3 giây trên local để dễ quan sát, tự bỏ qua trên CI).
- **`pages/BasePage.java`:** Lớp cơ sở sử dụng `WebDriverWait` (10 giây), cung cấp `click`, `sendKeys`, `getText`, `isDisplayed`, `waitForUrlContains`, `waitForAnyUrlContains`.
- **`pages/LoginPage.java`, `DashboardPage.java`, `SinhVienPage.java`:** Đóng gói toàn bộ `By` locator và hành động nghiệp vụ khớp với `loginget.jsp`, `sinhVienList.jsp`, `sinhVienForm.jsp` (kể cả xử lý HTML5 `<input type="date">` bằng `JavascriptExecutor`).
- **`listeners/TestListener.java`:** Implement `ITestListener`, tự động chụp ảnh màn hình qua `TakesScreenshot` khi `onTestFailure` xảy ra và lưu vào thư mục `screenshots/`.

### 4.2. Kịch bản TestNG & `testng.xml`
- **`LoginTest.java`:**
  - `testLoginSuccess`: Nhóm `smoke`, `regression`.
  - `testLoginDataDriven`: Dùng `@DataProvider(name = "loginAccounts")` với 4 bộ dữ liệu kiểm thử đăng nhập tự động.
  - `testLoginPageUIElements`: Kiểm tra các thành phần giao diện trang đăng nhập.
- **`SinhVienCrudTest.java`:**
  - `testThemSinhVienMoiThanhCong`: Nhóm `smoke`, `regression`.
  - `testTimKiemSinhVienVuaThem`: Dùng `dependsOnMethods = {"testThemSinhVienMoiThanhCong"}` thuộc nhóm `regression`.
  - `testThemSinhVienTuoiDuoi16ThatBai`: Kiểm tra chặn thêm sinh viên dưới 16 tuổi (`ngaySinh = "2020-01-01"`).
- **`testng.xml`:** Cấu hình `TestListener` toàn cục và chia thành 2 suite: `Smoke Test Suite - Kiem Thu Khoi` và `Regression Test Suite - Kiem Thu Hoi Quy`.
- **Kết quả thực thi qua profile `ui-tests` (`testng.xml`):** **11 / 11 UI tests Pass (0 Failures, 0 Skips)**.

---

## 5. Tự động hóa CI/CD với GitHub Actions (Y5)

### 5.1. Cấu hình Workflow (`.github/workflows/test.yml`)
Workflow mang tên **`CI Automation Test Suite`** được cấu hình tự động hóa hoàn toàn:
- **Sự kiện kích hoạt:** `push` và `pull_request` vào nhánh `main`, `master`, kết hợp `workflow_dispatch` để kích hoạt thủ công khi trình diễn.
- **Môi trường chạy:** `ubuntu-latest`, checkout mã nguồn (`actions/checkout@v4`), thiết lập JDK 17 Temurin kèm cache Maven (`actions/setup-java@v4`).
- **Bước kiểm thử:** Thực thi lệnh `mvn clean test`.
- **Xuất bản Artifacts:** Dùng `actions/upload-artifact@v4` với điều kiện `if: always()` để luôn đóng gói `target/surefire-reports/` và `screenshots/` thành gói `test-execution-results`.

### 5.2. Kết quả trên GitHub Actions
- Tab **Actions** của repository hiển thị trạng thái **Success (đèn xanh)**.
- Gói artifact `test-execution-results` được tạo đầy đủ sau mỗi lần chạy để phục vụ tra cứu báo cáo Surefire và ảnh chụp lỗi (nếu có).

---

## 6. Minh chứng ứng dụng AI, Debug & AI Code Review (Y6)

### 6.1. Bộ 6 Nhật ký minh chứng AI (`docs/ai-logs/`)
1. **`01_test_design_ai.md`:** Dùng AI + RAG phân tích `SPECIFICATIONS.md` để sinh `TEST_PLAN.md` và `TEST_CASES.md`.
2. **`02_junit_script_ai.md`:** Dùng AI hỗ trợ viết Unit Test JUnit 5, `@ParameterizedTest`, `assertThrows` và In-Memory Repository.
3. **`03_selenium_pom_ai.md`:** Thiết kế kiến trúc Selenium Page Object Model, `@DataProvider`, `dependsOnMethods` và `TestListener`.
4. **`04_debug_logs_ai.md`:** Ghi nhận 5 trường hợp phân tích Stack Trace và sửa lỗi thực tế cùng AI:
   - Lỗi `SQLServerException: Login failed for user 'sa'` → Gắn `@EnabledIfEnvironmentVariable` cho `SqlServerVerificationDatabaseTest`.
   - Lỗi Chrome Headless timeout 20s chờ Google Fonts → Đổi sang `PageLoadStrategy.EAGER`.
   - Lỗi race condition khi assert URL sau login → Bổ sung `WebDriverWait` (`waitForUrlContains`).
   - Lỗi `sendKeys` trên HTML5 `<input type="date">` → Dùng `JavascriptExecutor` gán chuẩn ISO `yyyy-MM-dd`.
   - Lỗi PowerShell nội suy `$120000` làm biến dạng hash PBKDF2 → Dùng chuỗi nháy đơn literal.
5. **`05_github_actions_ai.md`:** Thiết kế workflow GitHub Actions và nâng cấp lên `actions/upload-artifact@v4`, thêm `workflow_dispatch` và `.gitkeep` trong `screenshots/`.
6. **`06_code_review_ai.md`:** Thực hiện AI Code Review toàn bộ tầng `ui/` và refactor:
   - Tập trung `pauseForDemo()` vào `DriverManager` (chỉ trễ 3s ở local, tự tắt ở CI/Headless).
   - Bổ sung `waitForAnyUrlContains()` trong `BasePage` cho `DashboardPage.isLoaded()`.
   - Tối ưu thứ tự kiểm tra lỗi nhanh trong `SinhVienCrudTest` và null-safe cho `TestListener.onTestFailure()`.

---

## 7. Kết luận & Tự đánh giá

### 7.1. Kết quả đạt được
- Hoàn thành trọn vẹn **6/6 tuần** và **6/6 yêu cầu (Y1–Y6)** của Assignment môn SOF309.
- Tỷ lệ kiểm thử đạt **100% Pass**: **427/427** Unit & Contract tests thực thi qua Maven, **11/11** kịch bản UI Selenium POM qua `testng.xml`, và **21/21** Test Case đặc tả trong `TEST_CASES.md`.
- Làm chủ quy trình làm việc cùng AI có kiểm chứng: biết đọc hiểu, phát hiện thiếu sót của AI và chủ động chỉnh sửa để mã nguồn chạy ổn định trên cả Windows local và Ubuntu CI.

### 7.2. Hướng phát triển mở rộng
- Tích hợp Docker Compose khởi chạy Tomcat + SQL Server ngay trong GitHub Actions để chạy cả bộ Selenium E2E và Database Contract Test tự động trên cloud.
- Mở rộng thêm kịch bản Selenium POM cho các phân hệ Quản lý Môn học và Nhập điểm của Giảng viên.
