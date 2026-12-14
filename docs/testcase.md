# TEST CASE — MINI SHOP SERVLET/JSP

**Nguồn yêu cầu:** `BUSINESS_RULES.md`  
**Phương pháp:** Gen AI + RAG; Equivalence Partitioning (EP), Boundary Value Analysis (BVA), Negative Testing (NEG).  
**Phạm vi:** JUnit 5 (Service), TestNG (Servlet/Integration), Selenium (E2E UI).

> **Quy ước:** Expected Result được xác định theo BUSINESS_RULES.md. Actual Result/Status phản ánh log Maven đã cung cấp. Mỗi dòng dữ liệu trong một TC có thể là một lượt kiểm tra; số TC thiết kế không nhất thiết bằng số lượt chạy. Không sửa code ứng dụng trong tài liệu kiểm thử.

## 0. Tổng quan

| Bộ kiểm thử | Số TC | Phạm vi | Lệnh chạy |
|---|---:|---|---|
| JUnit 5 | 35 | AuthService, ProductService, DiscountService | `mvn test -Pjunit` |
| TestNG | 11 | LoginServlet, RegisterServlet, ProductServlet | `mvn test -Ptestng` |
| Selenium | 11 | Giao diện đăng nhập và quản lý sản phẩm | `mvn test -Pselenium` |
| **Tổng** | **57** | | |

**Quy ước trạng thái:** PASS = kết quả thực tế khớp Expected Result; FAIL = kết quả thực tế khác Expected Result. TestNG group `smoke` là tập con của bộ TestNG đầy đủ, không cộng lặp vào tổng.

## 1. JUnit 5 — Unit Test (Service)

Phạm vi: `AuthService`, `ProductService`, `DiscountService`.

| Mã TC | Tên Test Case | Loại | Class / Method đích | Input / Điều kiện kiểm thử | Expected Result | Actual Result / Status |
|---|---|---|---|---|---|---|
| TC_JU_01 | Đăng nhập hợp lệ | Positive | AuthService.login | admin / Admin@123 | Trả về User admin đang hoạt động | PASS |
| TC_JU_02 | Username đăng nhập rỗng | Negative | AuthService.login | username = "" | Từ chối đăng nhập bằng IllegalArgumentException | PASS |
| TC_JU_03 | Đăng nhập tài khoản bị khóa | Negative | AuthService.login | lockeduser / Lock@123 | Từ chối đăng nhập bằng IllegalStateException | PASS |
| TC_JU_04 | Đăng ký hợp lệ | Positive | AuthService.register | Username/email mới; mật khẩu hợp lệ, xác nhận trùng | Tạo User mới, role USER, active true | PASS |
| TC_JU_05 | Username ngắn hơn giới hạn | Negative / BVA | AuthService.register | Username = abc (3 ký tự) | Từ chối đăng ký | PASS |
| TC_JU_06 | Tạo sản phẩm hợp lệ | Positive | ProductService.create | sp005, giá 150000, SL 10, Phu kien | Tạo sản phẩm; mã chuẩn hóa SP005 | PASS |
| TC_JU_07 | Tạo sản phẩm trùng mã | Negative | ProductService.create | Mã SP001 đã tồn tại | Từ chối tạo và báo mã trùng | PASS |
| TC_JU_08 | Giá sản phẩm bằng 0 | Negative / BVA | ProductService.create | price = 0 | Từ chối vì giá phải lớn hơn 0 | PASS |
| TC_JU_09 | Số lượng tại giới hạn trên | Positive / BVA | ProductService.create | quantity = 10000 | Chấp nhận sản phẩm | PASS |
| TC_JU_10 | Tìm danh mục không phân biệt hoa thường | Positive | ProductService.search | keyword = PHU KIEN | Trả về sản phẩm phù hợp | PASS |
| TC_JU_11 | Tính tiền số lượng 4 | Positive / BVA | DiscountService.calculateFinalPrice | 100000 × 4, không coupon | 400000 | PASS |
| TC_JU_12 | Tính tiền số lượng 5 | Positive / BVA | DiscountService.calculateFinalPrice | 100000 × 5, không coupon | 475000 | PASS |
| TC_JU_13 | Tính tiền số lượng 10 | Positive / BVA | DiscountService.calculateFinalPrice | 100000 × 10, không coupon | 900000 | PASS |
| TC_JU_14 | SALE10 đạt ngưỡng và chạm mức giảm tối đa | Positive / BVA | DiscountService.calculateFinalPrice | 2000000 × 10, SALE10 | 17900000 | PASS |
| TC_JU_15 | VIP50K dưới ngưỡng sau giảm số lượng | Negative / BVA | DiscountService.calculateFinalPrice | 100000 × 5, VIP50K | 475000; không áp coupon vì afterBulk < 500000 | FAIL — thực tế 425000 |
| TC_JU_16 | Username đăng nhập null | Negative | AuthService.login | username = null | Từ chối bằng IllegalArgumentException | PASS |
| TC_JU_17 | Password đăng nhập rỗng | Negative | AuthService.login | password = "" | Từ chối đăng nhập | PASS |
| TC_JU_18 | Username không tồn tại | Negative / EP | AuthService.login | unknown / bất kỳ mật khẩu | Từ chối đăng nhập | PASS |
| TC_JU_19 | Sai mật khẩu | Negative | AuthService.login | admin / Wrong123 | Từ chối đăng nhập | PASS |
| TC_JU_20 | Username đăng ký dưới 4 ký tự | Negative / BVA | AuthService.register | Username 3 ký tự | Từ chối đăng ký | PASS |
| TC_JU_21 | Username đúng biên dưới | Positive / BVA | AuthService.register | Username 4 ký tự hợp lệ | Chấp nhận nếu chưa trùng | PASS |
| TC_JU_22 | Username vượt 20 ký tự | Negative / BVA | AuthService.register | Username 21 ký tự | Từ chối đăng ký | PASS |
| TC_JU_23 | Email không hợp lệ | Negative | AuthService.register | Email sai định dạng | Từ chối đăng ký | PASS |
| TC_JU_24 | SALE10 dưới ngưỡng sau giảm số lượng | Negative / BVA | DiscountService.calculateFinalPrice | 100000 × 5, SALE10 | 475000; không áp coupon vì afterBulk < 500000 | FAIL — thực tế 427500 |
| TC_JU_25 | Mật khẩu thiếu chữ hoa | Negative | AuthService.register | Mật khẩu chỉ chữ thường và số | Từ chối đăng ký | PASS |
| TC_JU_26 | Mật khẩu thiếu chữ số | Negative | AuthService.register | Mật khẩu không có chữ số | Từ chối đăng ký | PASS |
| TC_JU_27 | Xác nhận mật khẩu không khớp | Negative | AuthService.register | password khác confirmPassword | Từ chối đăng ký | PASS |
| TC_JU_28 | Tên sản phẩm ngắn hơn 3 ký tự | Negative / BVA | ProductService.create | name = ab | Từ chối tạo sản phẩm | PASS |
| TC_JU_29 | Giá sản phẩm âm | Negative | ProductService.create | price < 0 | Từ chối tạo sản phẩm | PASS |
| TC_JU_30 | Giá vượt 1 tỷ | Negative / BVA | ProductService.create | price = 1000000001 | Từ chối tạo sản phẩm | PASS |
| TC_JU_31 | Số lượng âm | Negative / BVA | ProductService.create | quantity = -1 | Từ chối tạo sản phẩm | PASS |
| TC_JU_32 | Số lượng vượt 10000 | Negative / BVA | ProductService.create | quantity = 10001 | Từ chối tạo sản phẩm | PASS |
| TC_JU_33 | Tìm kiếm với keyword rỗng | Positive | ProductService.search | keyword = "" | Trả về toàn bộ sản phẩm | PASS |
| TC_JU_34 | Xóa sản phẩm không tồn tại | Negative | ProductService.delete | ID không có trong danh sách | Trả về false | PASS |
| TC_JU_35 | Mã coupon không hợp lệ | Negative | DiscountService.calculateFinalPrice | coupon = INVALID | Ném IllegalArgumentException | PASS |

### Kết quả thực thi JUnit

Lệnh: `mvn test -Pjunit`

- Tổng: 35 tests
- Passed: 33
- Failed: 2
- Errors: 0
- Skipped: 0

Các TC FAIL: TC_JU_15 và TC_JU_24. Chi tiết xem [bug-report.md](bug-report.md).

## 2. TestNG — Servlet / Integration Test

Phạm vi: `LoginServlet`, `RegisterServlet`, `ProductServlet`.

| Mã TC | Tên Test Case | Loại | Class / Method đích | Input / Điều kiện kiểm thử | Expected Result | Actual Result / Status |
|---|---|---|---|---|---|---|
| TC_TN_01 | Đăng nhập hợp lệ | Positive | LoginServlet.doPost | admin / Admin@123 | Lưu currentUser vào session và redirect /products | PASS |
| TC_TN_02 | Đăng nhập sai mật khẩu | Negative | LoginServlet.doPost | admin / Wrong123 | Không tạo session đăng nhập; hiển thị lỗi | PASS |
| TC_TN_03 | Đăng nhập tài khoản bị khóa | Negative | LoginServlet.doPost | lockeduser / Lock@123 | Từ chối đăng nhập | PASS |
| TC_TN_04 | Đăng ký hợp lệ | Positive | RegisterServlet.doPost | Username/email mới; mật khẩu hợp lệ | Tạo tài khoản và redirect /login?registered=true | PASS |
| TC_TN_05 | Đăng ký username không hợp lệ | Negative / BVA | RegisterServlet.doPost | Username ngắn hơn 4 ký tự | Từ chối và hiển thị lỗi | PASS |
| TC_TN_06 | GET /products khi chưa đăng nhập | Negative | ProductServlet.doGet | Session không có currentUser | Redirect /login | PASS |
| TC_TN_07 | Thêm sản phẩm hợp lệ | Positive | ProductServlet.doPost | Mã mới; giá > 0; SL 0–10000 | Tạo sản phẩm thành công | PASS |
| TC_TN_08 | Thêm sản phẩm trùng mã | Negative | ProductServlet.doPost | Mã SP001 đã tồn tại | Từ chối và thông báo lỗi | PASS |
| TC_TN_09 | POST sản phẩm với giá không hợp lệ | Negative | ProductServlet.doPost | price = 0 | Không tạo sản phẩm; trả thông báo lỗi | PASS |
| TC_TN_10 | POST sản phẩm khi đã đăng nhập | Positive | ProductServlet.doPost | Session có currentUser; dữ liệu hợp lệ | Cho phép xử lý yêu cầu | PASS |
| TC_TN_11 | POST /products khi chưa đăng nhập | Negative | ProductServlet.doPost | Session không có currentUser | Redirect /login; không thay đổi dữ liệu | FAIL — mock response không nhận lệnh redirect |

### Kết quả thực thi TestNG

Lệnh: `mvn test -Ptestng`

- Tổng: 11 tests
- Passed: 10
- Failed: 1
- Errors: 0
- Skipped: 0

Lần chạy riêng group `smoke`: 4 tests, 0 failure. Đây là tập con của bộ TestNG, không cộng thêm vào tổng.

## 3. Selenium — End-to-End UI Automation

Phạm vi: giao diện đăng nhập, truy cập sản phẩm, tìm kiếm, thêm/cập nhật/xóa sản phẩm và đăng xuất.

| Mã TC | Tên Test Case | Loại | Page / Chức năng | Các bước / Dữ liệu chính | Expected Result | Actual Result / Status |
|---|---|---|---|---|---|---|
| TC_SE_01 | Hiển thị trang đăng nhập | Positive | Login page | Mở /login | Có ô username, password và nút đăng nhập | PASS |
| TC_SE_02 | Đăng nhập sai | Negative | Login page | Nhập thông tin đăng nhập sai và submit | Hiển thị lỗi; không vào trang sản phẩm | PASS |
| TC_SE_03 | Đăng nhập thành công | Positive | Login page | admin / Admin@123 | Vào /products và hiển thị danh sách | PASS |
| TC_SE_04 | Truy cập sản phẩm khi chưa đăng nhập | Negative | Product page | Mở trực tiếp /products ở phiên chưa đăng nhập | Chuyển về /login | PASS |
| TC_SE_05 | Tìm sản phẩm | Positive | Product page | Đăng nhập; tìm theo mã SP001 | Hiển thị sản phẩm phù hợp | PASS |
| TC_SE_06 | Thêm sản phẩm hợp lệ | Positive | Product page | Nhập mã mới, tên, giá, số lượng, danh mục | Thông báo thành công; sản phẩm xuất hiện | PASS |
| TC_SE_07 | Xóa sản phẩm | Positive | Product page | Tạo sản phẩm kiểm thử rồi xóa | Sản phẩm không còn trong danh sách | PASS |
| TC_SE_08 | Đăng xuất | Positive | Logout | Nhấn Đăng xuất | Trở về trang đăng nhập; phiên đăng nhập kết thúc | PASS |
| TC_SE_09 | Truy cập sản phẩm sau đăng xuất | Negative | Product page | Đăng xuất rồi mở /products trực tiếp | Bị chuyển về /login | PASS |
| TC_SE_10 | Cập nhật sản phẩm qua form sửa | Positive | Product edit form | Mở form sửa; thay đổi thông tin và lưu | Thông tin sản phẩm được cập nhật thành công | FAIL — hiển thị lỗi mã sản phẩm đã tồn tại: SPU1598 |
| TC_SE_11 | Tìm kiếm không có kết quả | Positive | Product page | Nhập từ khóa không tồn tại | Không có sản phẩm khớp; trang vẫn hoạt động | PASS |

### Kết quả thực thi Selenium

Lệnh: `mvn test -Pselenium`

- Tổng: 11 tests
- Passed: 10
- Failed: 1
- Errors: 0
- Skipped: 0

TC_SE_10 không đạt Expected Result; ghi nhận tại [bug-report.md](bug-report.md).

## 4. Ma trận bao phủ BUSINESS_RULES

| Quy tắc | JUnit 5 | TestNG | Selenium |
|---|---|---|---|
| BR-AUTH-01 — Đăng nhập | TC_JU_01–03, 16–19 | TC_TN_01–03 | TC_SE_01–04 |
| BR-AUTH-02 — Đăng ký | TC_JU_04–05, 20–27 | TC_TN_04–05 | — |
| BR-PROD-01 — Phân quyền /products | — (tầng Service) | TC_TN_06, TC_TN_11 | TC_SE_04, TC_SE_09 |
| BR-PROD-02 — Ràng buộc sản phẩm | TC_JU_06–09, 28–32 | TC_TN_07–10 | TC_SE_06, TC_SE_10 |
| BR-PROD-03 — Tìm kiếm và xóa | TC_JU_10, 33–34 | — | TC_SE_05, TC_SE_07, TC_SE_11 |
| BR-DISC-01 — Đầu vào tính tiền | TC_JU_35 | — | — |
| BR-DISC-02 — Giảm theo số lượng | TC_JU_11–13 | — | — |
| BR-DISC-03 — Coupon | TC_JU_14–15, 24, 35 | — | — |

## 5. Gen AI + RAG và kỹ thuật thiết kế

1. **Knowledge source:** dùng `BUSINESS_RULES.md` làm nguồn quy tắc nghiệp vụ.
2. **Grounding:** Expected Result được đối chiếu với quy tắc BR tương ứng, không lấy hành vi hiện tại của code làm chuẩn.
3. **EP:** chia đầu vào thành nhóm hợp lệ và không hợp lệ, ví dụ tài khoản hoạt động/tài khoản bị khóa.
4. **BVA:** kiểm tra các giá trị biên username 4–20 ký tự, password 6–20 ký tự, quantity 0–10000, số lượng mua 4/5/10 và ngưỡng coupon 500000.
5. **NEG:** kiểm tra dữ liệu rỗng, sai mật khẩu, tài khoản trùng, giá không hợp lệ, mã sản phẩm trùng và coupon không hợp lệ.
6. **Evidence:** lưu log Maven và ảnh chụp kết quả kiểm thử. Chỉ xác nhận PASS/FAIL theo kết quả chạy thực tế.
