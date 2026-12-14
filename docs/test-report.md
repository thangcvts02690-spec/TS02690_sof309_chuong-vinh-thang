# TEST REPORT — MINI SHOP SERVLET/JSP

**Mục đích:** tổng hợp kết quả thực thi JUnit 5, TestNG và Selenium.  
**Test case:** [testcase.md](testcase.md) · **Defect log:** [bug-report.md](bug-report.md)

## 1. Môi trường kiểm thử

- Dự án: Mini Shop Servlet/JSP
- Công cụ build/test: Maven
- Framework: JUnit 5, TestNG, Selenium
- Trình duyệt: Google Chrome
- Ứng dụng kiểm thử: localhost
- Nguồn quy tắc nghiệp vụ: `BUSINESS_RULES.md`

## 2. Kết quả tổng hợp

| Bộ kiểm thử | Lệnh chạy | Tổng | Passed | Failed | Errors | Skipped |
|---|---|---:|---:|---:|---:|---:|
| JUnit 5 | `mvn test -Pjunit` | 35 | 33 | 2 | 0 | 0 |
| TestNG đầy đủ | `mvn test -Ptestng` | 11 | 10 | 1 | 0 | 0 |
| Selenium | `mvn test -Pselenium` | 11 | 10 | 1 | 0 | 0 |
| **Tổng** | | **57** | **53** | **4** | **0** | **0** |

**Tỷ lệ Passed:** 53/57 = 92,98%.

> TestNG group `smoke` chạy riêng có 4 tests, 0 failures. Đây là tập con của 11 tests TestNG đầy đủ nên không cộng thêm vào tổng.

## 3. Danh sách test case không đạt

| Mã lỗi | Test Case | Expected Result | Actual Result | Bộ kiểm thử |
|---|---|---|---|---|
| BUG-001 | TC_JU_15 | Giá cuối 475000; không áp VIP50K khi afterBulk < 500000 | 425000 | JUnit |
| BUG-002 | TC_JU_24 | Giá cuối 475000; không áp SALE10 khi afterBulk < 500000 | 427500 | JUnit |
| BUG-003 | TC_TN_11 | Redirect /login khi POST /products chưa đăng nhập | Mock response không nhận lệnh redirect | TestNG |
| BUG-004 | TC_SE_10 | Cập nhật sản phẩm thành công | Báo mã sản phẩm đã tồn tại: SPU1598 | Selenium |

Chi tiết từng lỗi, điều kiện tái hiện và ghi chú giới hạn bằng chứng xem [bug-report.md](bug-report.md).

## 4. Lệnh thực thi

Chạy từng bộ kiểm thử tại thư mục chứa `pom.xml`:

```powershell
mvn test -Pjunit
mvn test -Ptestng
mvn test -Pselenium
```

Chạy riêng nhóm smoke của TestNG:

```powershell
mvn test -Ptestng -Dgroups=smoke
```

Nếu máy chưa cấu hình Maven trong PATH, gọi trực tiếp file `mvn.cmd` bằng đường dẫn Maven đã cài trên máy.

## 5. Vị trí báo cáo và bằng chứng

Sau khi chạy Maven, kiểm tra các thư mục được sinh trong `target/`:

| Bộ kiểm thử | Vị trí thường dùng | Mục đích |
|---|---|---|
| JUnit | `target/surefire-reports/` | Kết quả theo test class, số lượng pass/fail và stack trace |
| TestNG | `target/surefire-reports/` | Kết quả TestNG, method không đạt |
| Selenium | `target/surefire-reports/` | Kết quả thực thi UI test |
| Selenium screenshots | Theo cấu hình của Selenium test trong dự án | Ảnh bằng chứng khi chạy test |

Tên và sự tồn tại của report/ảnh phụ thuộc cấu hình hiện tại và lần chạy thực tế. Chỉ đính kèm ảnh/log thực sự được tạo trên máy; không tạo ảnh minh họa thay cho bằng chứng.

## 6. Kết luận

Ba bộ kiểm thử đã ghi nhận tổng cộng 57 tests, trong đó 53 Passed và 4 Failed. Các trường hợp không đạt được giữ nguyên trạng thái để theo dõi, không tự kết luận đã sửa. Sau khi nhóm phát triển sửa lỗi, cần chạy lại đúng bộ test liên quan và cập nhật kết quả, log cùng bằng chứng mới.
