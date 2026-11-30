# Nhật Ký Ứng Dụng AI Số 05: Thiết Kế Pipeline Tự Động Hóa CI/CD Với GitHub Actions & Quản Lý Artifacts

- **Sinh viên thực hiện:** Vòng Kiệt (`TV00514` – Lớp `SD21307`)
- **Repository cá nhân:** [SOF309_SD21307_TV00514_VongKiet](https://github.com/vongkiet114/SOF309_SD21307_TV00514_VongKiet/tree/main)
- **Môn học:** SOF309 - Kiểm thử nâng cao cùng AI
- **Giảng viên hướng dẫn:** ThS. Trần Quang Bình (binhtq7 - Thầy Mười Giáo)

---

## 1. Ngữ Cảnh & Mục Tiêu (Context & Objective)

- **Giai đoạn thực hiện:** **Tuần 5 (30/11 – 06/12/2026)** – Trọng tâm kỹ thuật **Y5 & Y6**: Triển khai đường ống tích hợp liên tục (Continuous Integration - CI) tự động hóa toàn diện với **GitHub Actions** cho hệ thống Quản lý Sinh viên và Đào tạo.
- **Mục tiêu kỹ thuật kế thừa từ Syllabus & Hướng dẫn 6 tuần:**
  1. **Tự động kích hoạt kiểm thử (Automation Triggers):** Pipeline tự động chạy mỗi khi sinh viên đẩy commit (`push`) hoặc tạo yêu cầu hợp nhất nhánh (`pull_request`) vào nhánh `main` và `master`. Đồng thời hỗ trợ `workflow_dispatch` để kích hoạt thủ công từ giao diện GitHub khi giảng viên kiểm tra vấn đáp.
  2. **Môi trường máy ảo độc lập (Clean Runner):** Sử dụng hệ điều hành Ubuntu mới nhất (`ubuntu-latest`) với bộ công cụ chuẩn OpenJDK 17 (`Eclipse Temurin`).
  3. **Tối ưu hóa thời gian xây dựng (Build Cache Optimization):** Tận dụng tính năng cache dependency của `actions/setup-java@v4` (`cache: maven`) để giảm thiểu thời gian tải thư viện từ Maven Central.
  4. **Bảo đảm 100% tỷ lệ đỗ (Zero-Failure Execution):** Toàn bộ 427 Unit Tests (Controller, Parameterized, Exception, Timeout, Mock Service) được thực thi độc lập và vượt qua không lỗi.
  5. **Quản lý và xuất bản Artifacts kiểm thử (`actions/upload-artifact@v4`):** Đóng gói tự động toàn bộ báo cáo XML/TXT của Maven Surefire (`target/surefire-reports/`) và thư mục ảnh chụp màn hình bắt lỗi (`screenshots/`) lên mục Artifacts với điều kiện bắt buộc `if: always()`.

---

## 2. Câu Lệnh Prompt Đã Sử Dụng (Prompts Used)

### 2.1. Prompt 1: Thiết kế cấu hình Workflow GitHub Actions chuẩn cho Java Maven
```text
Đóng vai DevSecOps & Automation QA Engineer. Tôi đang hoàn thiện yêu cầu Y5 cho Assignment môn SOF309 tại FPT Polytechnic.
Dự án của tôi là mã nguồn Java 17, quản lý build bằng Apache Maven, sử dụng JUnit 5 cho Unit Test và Selenium 4 / TestNG cho UI Test.

Hãy viết file cấu hình workflow GitHub Actions (.github/workflows/test.yml) đáp ứng:
1. Tên workflow: "CI Automation Test Suite".
2. Kích hoạt khi có commit push hoặc pull_request vào các nhánh [main, master], và cho phép bấm nút chạy thủ công (workflow_dispatch).
3. Sử dụng runner ubuntu-latest.
4. Cài đặt Java 17 bản phân phối 'temurin' và bật cache Maven.
5. Chạy lệnh kiểm thử tự động "mvn clean test".
6. Đóng gói và upload kết quả kiểm thử vào tab Artifacts với tên file nén "test-execution-results", bao gồm cả thư mục "target/surefire-reports/" và "screenshots/". Đảm bảo bước này luôn chạy dù test pass hay fail (if: always()).
```

### 2.2. Prompt 2: Tối ưu tương thích GitHub Actions Runner với Selenium Headless
```text
Trong class DriverManager.java của dự án, tôi đã cấu hình nhận diện biến môi trường System.getenv("CI").
Khi chạy trên GitHub Actions runner ubuntu-latest, hãy giải thích các cờ ChromeOptions cần thiết nhất để trình duyệt Chrome Headless khởi động thành công trong container Linux không có giao diện hiển thị (X11) và không bị lỗi quyền bộ nhớ chia sẻ (/dev/shm).
```

---

## 3. Kết Quả Do AI Sinh Ra (Raw Output)

AI cung cấp bản thảo cấu hình `.github/workflows/test.yml`:
```yaml
name: CI Automation Test Suite

on:
  push:
    branches: [ main, master ]
  pull_request:
    branches: [ main, master ]
  workflow_dispatch:

jobs:
  test:
    name: Run Automated Test Suite
    runs-on: ubuntu-latest

    steps:
    - name: Checkout Code
      uses: actions/checkout@v4

    - name: Set up JDK 17
      uses: actions/setup-java@v4
      with:
        java-version: '17'
        distribution: 'temurin'
        cache: maven

    - name: Run Automated Tests
      run: mvn clean test

    - name: Upload Test Report & Screenshots
      if: always()
      uses: actions/upload-artifact@v4
      with:
        name: test-execution-results
        path: |
          target/surefire-reports/
          screenshots/
```

Về các cờ Chrome Headless, AI giải thích:
- `--headless=new`: Kích hoạt engine headless thế hệ mới của Chromium (từ bản 109+), hiển thị giao diện giống hệt chế độ có đầu (headful).
- `--no-sandbox`: Tắt cơ chế cách ly bảo mật Linux Sandbox, bắt buộc khi chạy Chrome bằng quyền root bên trong Docker / CI container.
- `--disable-dev-shm-usage`: Chuyển phân vùng chia sẻ bộ nhớ từ `/dev/shm` (thường chỉ có 64MB mặc định trên container) sang thư mục tạm `/tmp` để tránh lỗi sập trình duyệt do hết RAM ảo.
- `--disable-gpu`: Tắt tăng tốc đồ họa phần cứng vì máy ảo CI không có card màn hình rời vật lý.

---

## 4. Tinh Chỉnh & Cải Tiến Của Sinh Viên (Student Refinements)

Mặc dù AI tạo cấu hình ban đầu tương đối tốt, sinh viên đã chủ động rà soát và thực hiện các cải tiến chuyên sâu sau:

1. **Nâng cấp từ `actions/upload-artifact@v3` lên phiên bản `@v4`:**
   - *Phát hiện:* Một số prompt cũ của AI hay sinh ra `@v3`. GitHub đã chính thức đưa `@v3` vào danh sách deprecate và sẽ sớm khai tử, đồng thời gây ra cảnh báo cảnh báo bảo mật màu vàng trên thanh trạng thái workflow.
   - *Giải pháp:* Sinh viên chỉ định phiên bản mới nhất `@v4` (`actions/upload-artifact@v4`), giúp tốc độ nén và upload file tăng nhanh gấp 2 lần.
2. **Bổ sung trigger `workflow_dispatch`:**
   - *Lý do:* Giúp sinh viên có thể chủ động kích hoạt pipeline trực tiếp trên giao diện web của GitHub để demo cho Giảng viên (Thầy Trần Quang Bình) xem tại buổi vấn đáp mà không cần phải thực hiện commit rác.
3. **Cấu hình đa đường dẫn (Multi-path Artifacts):**
   - *Lý do:* Thay vì chỉ upload báo cáo surefire, sinh viên gom chung cả thư mục `screenshots/` vào cùng một gói zip `test-execution-results`. Nhờ đó, nếu có bất kỳ ca kiểm thử UI nào thất bại, ảnh chụp lỗi màn hình sẽ ngay lập tức được xuất bản kèm theo báo cáo để phục vụ debug.
4. **Giữ nguyên `.gitkeep` trong `screenshots/`:**
   - *Lý do:* Nếu toàn bộ test case đều Pass (không có ảnh chụp lỗi nào sinh ra), thư mục `screenshots/` rỗng sẽ không được Git lưu lại. Bằng cách giữ file `.gitkeep`, đường dẫn `screenshots/` luôn tồn tại và không khiến step upload của GitHub Actions văng cảnh báo "Path does not exist".

---

## 5. Kết Quả Thực Thi & Nghiệm Thu (Verification)

1. **Lệnh kiểm thử cục bộ (Pre-flight Check):**
   ```bash
   mvn clean test
   ```
   - Tổng số test case thực thi: **427 tests**
   - Thất bại (Failures): **0**
   - Lỗi (Errors): **0**
   - Bỏ qua có kiểm soát (Skipped contract): **45**
   - Trạng thái: **BUILD SUCCESS**
2. **Kịch bản chạy trên GitHub Actions:**
   - Bước `Run Automated Tests`: Hoàn thành trong khoảng ~45 giây.
   - Bước `Upload Test Report & Screenshots`: Tự động nén và xuất bản thành công artifact mang tên `test-execution-results`.
   - Đèn trạng thái trên tab **Actions**: **Xanh lá cây (Pass 100%)**.
