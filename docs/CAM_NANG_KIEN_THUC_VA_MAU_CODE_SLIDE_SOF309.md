# CẨM NANG KIẾN THỨC & MẪU CODE CHUẨN THEO 8 SLIDE SOF309 (FPT POLYTECHNIC)

Tài liệu tổng hợp toàn bộ kiến thức, cấu trúc code và quy chuẩn đánh giá từ **Slide 1 → Slide 8** và **Assignment-SOF309.pdf**, dùng làm bộ khung chuẩn để khi nhận đề thi riêng có thể triển khai nhanh **Test Plan → Test Cases → JUnit → Selenium → TestNG → Báo cáo & Bảo vệ**.

---

## I. TỔNG HỢP KIẾN THỨC & CODE TỪNG SLIDE (SLIDE 1 → SLIDE 8)

### 1. Slide 1–3: Kiểm thử đơn vị (JUnit)
- **Khái niệm & Mục tiêu:** Kiểm thử từng dòng lệnh, hàm/phương thức, module; phát hiện lỗi sớm để giảm chi phí; đảm bảo mỗi test độc lập bằng **Test Doubles** (`Mock`, `Stub`, `Fake`).
- **Test Fixture & Vòng đời thực thi:**
  - JUnit 4 (theo Slide): `@BeforeClass` (`static`) → `@Before` → `@Test` → `@After` → `@AfterClass` (`static`).
  - JUnit 5 (dự án Maven hiện đại): `@BeforeAll` → `@BeforeEach` → `@Test` → `@AfterEach` → `@AfterAll`.
- **Assertions chính:** `assertEquals`, `assertTrue`, `assertFalse`, `assertNull`, `assertNotNull`, `assertSame`, `assertNotSame`, `assertArrayEquals`, `fail()`.
- **Test Suite & Runner (Slide 2):**
  - Gom nhiều class test: `@RunWith(Suite.class)` + `@Suite.SuiteClasses({Test1.class, Test2.class})`.
  - Chạy bằng `JUnitCore.runClasses(...)` trả về `Result` (`getFailures()`, `wasSuccessful()`).
- **Kỹ thuật nâng cao (Slide 3):**
  - **Exception Test:**
    - JUnit 4: `@Test(expected = ArithmeticException.class)`, `try-catch` + `fail()`, hoặc `@Rule public ExpectedException thrown = ExpectedException.none();`.
    - JUnit 5: `assertThrows(Exception.class, () -> ...)`.
  - **Ignore & Timeout:**
    - JUnit 4: `@Ignore("...")`, `@Test(timeout = 500)`.
    - JUnit 5: `@Disabled`, `@Timeout(value = 2, unit = TimeUnit.SECONDS)`.
  - **ErrorCollector (gom nhiều lỗi trong 1 lần chạy):** `@Rule public ErrorCollector collector = new ErrorCollector();` dùng `collector.addError(new Throwable(...))` / `collector.checkThat(...)`.
  - **Parameterized Test:**
    - JUnit 4 (Slide 3): `@RunWith(Parameterized.class)` + Constructor + `@Parameterized.Parameters public static Collection input() { return Arrays.asList(new Object[][]{...}); }`.
    - JUnit 5: `@ParameterizedTest` + `@CsvSource` / `@ValueSource`.

---

### 2. Slide 4–6: TestNG & Kết hợp Selenium WebDriver
- **Tại sao dùng TestNG (Slide 4 & 8):** Hỗ trợ quản lý suite qua `testng.xml`, **Dependency Test** (`dependsOnMethods`, `dependsOnGroups` — JUnit 4 không có), phân nhóm `groups`, chạy song song (`parallel`), và sinh báo cáo HTML/XML tự động.
- **Thứ tự thực thi Annotations TestNG (Slide 6):**
  `@BeforeSuite` → `@BeforeTest` → `@BeforeClass` (không cần `static`) → `@BeforeMethod` → `@Test` → `@AfterMethod` → `@AfterClass` → `@AfterTest` → `@AfterSuite`.
- **Priority (Slide 6):** `@Test(priority = 0)`, `@Test(priority = 1)` — số nhỏ chạy trước.
- **Ignore & Timeout trong TestNG (Slide 8):**
  - Bỏ qua test: `@Test(enabled = false)` (khác `@Ignore` của JUnit 4).
  - Timeout: `@Test(timeOut = 1000)` (lưu ý chữ `O` viết hoa trong `timeOut` của TestNG, khác `timeout` viết thường của JUnit 4).
- **Test Groups & `testng.xml` (Slide 5):**
  - Gắn nhãn: `@Test(groups = "Smoke Test")` hoặc `@Test(groups = {"smoke", "regression"})`.
  - Cấu hình trong `testng.xml`: `<groups><run><include name="smoke"/></run></groups>` hoặc chạy theo `<package name="..."/>` / `<class name="..."/>`.
- **Data-Driven Testing (Slide 6 & 8):**
  - `@Parameters({ "UserName", "Passcode" })` lấy từ `<parameter name="..." value="..."/>` trong `testng.xml`.
  - `@Optional("giaTriMacDinh")` cung cấp giá trị mặc định nếu XML không truyền tham số.
  - `@DataProvider(name = "...")` trả về `Object[][]` cho bộ dữ liệu lớn.
- **Exception Test trong TestNG (Slide 8):** `@Test(expectedExceptions = ArithmeticException.class)`.
- **Selenium WebDriver cơ bản (Slide 5):**
  - Điều khiển trình duyệt trực tiếp qua `WebDriver driver = new ChromeDriver();`, `driver.get(url)`, `driver.getTitle()`, `driver.findElement(By...)`, `driver.close()` / `driver.quit()`.
  - Kết hợp chuẩn **Page Object Model (POM)** + `WebDriverWait` + `ITestListener` (`TakesScreenshot` khi `onTestFailure`) để chống flaky và chụp ảnh lỗi.

---

### 3. Slide 7–8: Báo cáo TestNG (HTML, XML, Excel) & So sánh JUnit vs TestNG
- **Thư mục báo cáo mặc định (Slide 7):** `./test-output/`
  - `index.html`: Chia 3 vùng (*Test Results Summary*, *Suite Pane* gồm `Info` + `Results`, *Suite Details Pane* xem `Tests`, `Groups`, `Times`, `Chronological view`).
  - `emailable-report.html`: Báo cáo tóm tắt dạng bảng + chi tiết từng method + stack trace Exception để gửi email.
  - `test-output/old/<suite>/index.html`: Giao diện báo cáo kiểu cũ.
  - `testng-failed.xml`: Chứa riêng các test case bị fail để chạy lại nhanh.
  - `testng-results.xml`: File XML tổng hợp chi tiết kết quả thực thi.
- **Xuất kết quả TestNG ra Excel (Slide 8):**
  - Dùng **Apache POI** (`HSSFWorkbook` / `XSSFWorkbook`) + `Map<String, Object[]> TestNGResults` (hoặc `LinkedHashMap` để giữ thứ tự), ghi Pass/Fail ở từng `@Test` và xuất file `.xls`/`.xlsx` trong `@AfterClass` (`FileOutputStream`).
- **So sánh JUnit 4 vs TestNG (Slide 8):**
  - Cả hai đều hỗ trợ Annotation, Suite, Ignore, Exception, Timeout, Parameterized.
  - Điểm khác biệt chính: TestNG hỗ trợ **Dependency Test**, **Group**, **@Before/@AfterSuite & Test**, không bắt buộc `static` ở `@BeforeClass`, cấu hình linh hoạt bằng `testng.xml`, và có sẵn HTML/XML Report.

---

### 4. Yêu cầu Assignment SOF309 (`Assignment-SOF309.pdf`)
- **Y1:** Build và chạy hoàn chỉnh ứng dụng Web.
- **Y2:** Thiết kế Test Case & Tài liệu (dùng Gen AI + kỹ thuật RAG với business rules để sinh Test Plan ngắn gọn + bộ Test Case chi tiết; lưu prompt + bản AI sinh + bản sinh viên sửa).
- **Y3:** Cài đặt và cấu hình JUnit, viết Unit Test bám sát Y2 và cập nhật kết quả Y2.
- **Y4:** Cài đặt và cấu hình Selenium + TestNG tự động kiểm thử Đăng ký, Đăng nhập và CRUD 1 giao diện tự chọn.
- **Y5:** Đưa code lên GitHub, viết GitHub Actions workflow tự động chạy khi `push`/`pull_request`, hỗ trợ chạy group `smoke`, upload report lên Artifacts.
- **Y6 (Điểm A 80%–100%):** Minh chứng AI đầy đủ cho các giai đoạn: Thiết kế Test Case/Plan, Viết Page Object & Test Script, Xử lý lỗi & Debug, Viết GitHub Actions, Tối ưu & Review.

---

## II. QUY TRÌNH TRIỂN KHAI NHANH KHI VÀO THI NHẬN ĐỀ RIÊNG

Khi thầy giao đề riêng (ví dụ: 1 dự án Web Java hoặc tập chức năng cụ thể), ta sẽ thực hiện lần lượt theo **5 bước chuẩn**:

1. **Bước 1 — Đọc đề & Đặc tả (Y1–Y2):**
   - Liệt kê các màn hình/URL, các phương thức Controller/Service, các trường dữ liệu và ràng buộc biên (độ dài, giá trị min/max, định dạng, trùng lặp, phân quyền).
   - Lập nhanh **Test Plan** ngắn gọn + **Bảng Test Cases** (áp dụng Phân vùng tương đương + Phân tích giá trị biên).
2. **Bước 2 — Viết JUnit Test (Y3):**
   - Phủ các phương thức xử lý chính bằng `@Test`, `@ParameterizedTest` (`@CsvSource`/`@ValueSource`) hoặc `@Parameters`, kiểm tra ngoại lệ (`assertThrows` / `expected`) và timeout.
   - Đảm bảo chạy độc lập (Mock/Fake DB) và pass 100%.
3. **Bước 3 — Viết Selenium POM + TestNG (Y4):**
   - Tạo `DriverManager`, `BasePage`, các Page class tương ứng màn hình trong đề.
   - Tạo TestNG class với `groups = {"smoke", "regression"}`, `@DataProvider` / `@Parameters`, `dependsOnMethods`, `priority`, `ITestListener` chụp ảnh lỗi, và `testng.xml`.
   - Kiểm tra báo cáo sinh ra tại `test-output/index.html`, `test-output/emailable-report.html` (và xuất Excel nếu đề yêu cầu).
4. **Bước 4 — Cấu hình CI/CD & Hoàn thiện Bảng 3×3 (Y5):**
   - Đảm bảo `.github/workflows/test.yml` chạy `mvn clean test` (hỗ trợ `smoke` và upload report Artifacts).
   - Luôn xuất **Bảng Báo cáo / Trình bày 3×3** đúng mẫu thầy yêu cầu khi đi thi đề riêng:

| Báo Cáo / Trình bày | JUnit | TestNG | Selenium |
| :--- | :--- | :--- | :--- |
| **Testcase** | *(Liệt kê các Testcase Unit Test)* | *(Suite / Group / DataProvider / dependsOnMethods)* | *(Kịch bản E2E UI trên trình duyệt)* |
| **Các class đã code** | *(Các `*Test.java` JUnit)* | *(File `testng.xml`, `*Test.java`, `TestListener`)* | *(DriverManager, BasePage, các Page Object)* |
| **Kết Quả** | *(Số ca run / pass / fail / skip)* | *(Số ca pass / fail / skip + report `test-output/`)* | *(Kết quả chạy trên trình duyệt + ảnh `screenshots/`)* |
5. **Bước 5 — Chuẩn bị Bảo vệ (Y6):**
   - Lưu lại minh chứng AI (Prompt → Output AI → Điểm bạn tự sửa) và sẵn sàng demo trực tiếp + trả lời vấn đáp.

---

## III. KỊCH BẢN DEMO & VẤN ĐÁP BẢO VỆ VỚI THẦY

### 1. Trình tự Demo chuẩn trong 5–6 phút (mở sẵn trước khi lên bàn bảo vệ)
1. **Mở Slide / Báo cáo tổng kết (1 phút):**
   - Giới thiệu nhanh đề tài Web, bảng ma trận 3×3 (`JUnit` | `TestNG` | `Selenium` × `Testcase` | `Các class đã code` | `Kết Quả`).
2. **Demo JUnit Test (1 phút):**
   - Chạy `mvn test` (hoặc Run JUnit trong IntelliJ) cho thấy toàn bộ Unit Test pass 100%, chỉ rõ chỗ dùng `@ParameterizedTest` / `@Parameters` và `assertThrows` / `expected`.
3. **Demo Selenium + TestNG (2 phút):**
   - Mở `testng.xml`, chỉ rõ `<groups>` (`smoke`, `regression`) và `<listener>`.
   - Chạy trực tiếp trên trình duyệt Chrome (tốt nhất có server local bật sẵn để không bị fail kết nối), sau đó mở `test-output/emailable-report.html` và `test-output/index.html` (nếu có fail thì chỉ ảnh tự chụp trong `screenshots/`).
4. **Demo GitHub Actions & Minh chứng AI (1–2 phút):**
   - Mở tab **Actions** trên GitHub cho thấy workflow chạy xanh và file Artifact `test-execution-results`.
   - Mở nhanh `docs/ai-logs/` chỉ rõ **Prompt đã hỏi** và **chỗ AI làm thiếu/sai mà bạn đã tự sửa**.

---

### 2. Bộ câu hỏi vấn đáp thầy hay hỏi & Cách trả lời ngắn gọn

1. **Em phân tích giá trị biên / phân vùng tương đương trong Test Case như thế nào?**
   - *Trả lời:* Với mỗi trường nhập liệu có giới hạn (ví dụ độ dài mật khẩu $\ge 6$, tuổi $\ge 16$, điểm $\in [0, 10]$), em chia vùng hợp lệ/không hợp lệ và chọn các điểm ngay biên (`5`, `6`; `15`, `16`; `-0.1`, `0.0`, `10.0`, `10.1`) đưa vào `@ParameterizedTest` / `@DataProvider`.
2. **Tại sao phải dùng Page Object Model (POM)? Khác gì viết hết vào 1 class test?**
   - *Trả lời:* POM tách riêng locator + hành động trang (`pages/`) khỏi kịch bản kiểm thử (`tests/`). Khi giao diện đổi ID/XPath chỉ cần sửa đúng 1 chỗ trong Page class, không phải sửa hàng loạt file test.
3. **Tại sao dùng `WebDriverWait` thay vì `Thread.sleep()`?**
   - *Trả lời:* `Thread.sleep()` chờ cứng làm chậm cả suite hoặc vẫn fail nếu mạng chậm hơn thời gian ngủ; `WebDriverWait` chờ động theo điều kiện (`visibilityOfElementLocated`, `elementToBeClickable`, `urlContains`) — sẵn sàng lúc nào chạy tiếp ngay lúc đó. *(Nếu có `pauseForDemo` thì nói rõ chỉ dùng để trình diễn chậm trên local và tự tắt ở CI/Headless).*
4. **TestNG khác gì JUnit? Tại sao bài này dùng cả hai?**
   - *Trả lời:* JUnit mạnh và gọn cho Unit Test từng hàm/Controller (không cần `testng.xml`); TestNG mạnh hơn cho kiểm thử tích hợp/UI nhờ hỗ trợ `dependsOnMethods`, phân nhóm `groups`, `testng.xml`, `@DataProvider`, và sinh sẵn báo cáo `index.html` / `emailable-report.html`.
5. **Thứ tự chạy các annotation trong TestNG là gì? `priority` và `dependsOnMethods` khác nhau sao?**
   - *Trả lời:* Thứ tự là `@BeforeSuite` → `@BeforeTest` → `@BeforeClass` → `@BeforeMethod` → `@Test` → `@AfterMethod` → `@AfterClass` → `@AfterTest` → `@AfterSuite`. `priority` chỉ sắp xếp thứ tự chạy (hàm trước fail thì hàm sau vẫn chạy); còn `dependsOnMethods` tạo ràng buộc phụ thuộc (hàm trước fail thì hàm sau bị `SKIP`).
6. **GitHub Actions chạy Selenium như thế nào khi trên cloud không có màn hình?**
   - *Trả lời:* Trong `DriverManager`, em kiểm tra biến môi trường `CI` để tự bật cờ `--headless=new`, `--no-sandbox`, `--disable-dev-shm-usage`. Trong `.github/workflows/test.yml`, bước upload artifact dùng `if: always()` để dù test pass hay fail vẫn lưu lại báo cáo và ảnh lỗi.
7. **Trong quá trình dùng AI, có chỗ nào AI làm sai hoặc thiếu mà em phải tự sửa không?**
   - *Trả lời:* Nêu 2–3 ví dụ thực tế trong `docs/ai-logs/` (ví dụ: AI quên gắn `@EnabledIfEnvironmentVariable` cho DB test gây fail trên CI; Chrome Headless timeout 20s do `PageLoadStrategy.NORMAL` chờ font ngoài nên phải đổi sang `EAGER`; ô `<input type="date">` phải xử lý bằng `JavascriptExecutor`).

