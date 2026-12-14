# TÀI LIỆU KIỂM THỬ — MINI SHOP

Tài liệu kiểm thử đã được sắp xếp theo cấu trúc thư mục `docs/`, tham khảo cách tổ chức của [SOF309ProjectTestDemo](https://github.com/nhan0x/SOF309ProjectTestDemo/tree/main/docs).

- [Test Case — docs/testcase.md](docs/testcase.md): thiết kế test case JUnit 5, TestNG, Selenium và ma trận bao phủ BUSINESS_RULES.
- [Test Report — docs/test-report.md](docs/test-report.md): tổng hợp lệnh chạy, kết quả Pass/Fail và vị trí lưu báo cáo.
- [Bug Report — docs/bug-report.md](docs/bug-report.md): mô tả 4 lỗi được ghi nhận, Expected/Actual và cách theo dõi sau khi sửa.
- [Business Rules — BUSINESS_RULES.md](BUSINESS_RULES.md): nguồn quy tắc nghiệp vụ dùng làm căn cứ xác định Expected Result.

## Kết quả kiểm thử đã ghi nhận

| Bộ kiểm thử | Tổng | Passed | Failed |
|---|---:|---:|---:|
| JUnit 5 | 35 | 33 | 2 |
| TestNG | 11 | 10 | 1 |
| Selenium | 11 | 10 | 1 |
| **Tổng** | **57** | **53** | **4** |

Lưu ý: TestNG smoke 4 tests là tập con của TestNG đầy đủ, không cộng lặp vào tổng. Kết quả chỉ được cập nhật sau khi chạy test và có log/bằng chứng tương ứng.
