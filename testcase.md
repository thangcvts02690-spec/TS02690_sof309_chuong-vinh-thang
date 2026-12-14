# TÀI LIỆU TEST CASE — MINI SHOP SERVLET/JSP

- Dự án: Mini Shop Servlet/JSP
- Nguồn quy tắc nghiệp vụ: `BUSINESS_RULES.md`
- Phạm vi: JUnit 5 (Service), TestNG (Servlet/Integration), Selenium (E2E UI).
- Kỹ thuật: Equivalence Partitioning (EP), Boundary Value Analysis (BVA), Negative Testing.
- Môi trường ghi nhận: Maven; Chrome/Selenium cho E2E; ứng dụng chạy tại localhost:8080.

> **Quy ước kết quả:** Expected Result là kết quả mong đợi theo BUSINESS_RULES.md. Actual Result chỉ ghi theo lần chạy thực tế. Không đánh dấu một test là PASS chỉ vì đã thiết kế expected result.

## 1. JUnit 5 — Unit Test (Service)

Phạm vi nghiệp vụ: AuthService, ProductService, DiscountService.

| Mã TC | Nội dung kiểm thử | Dữ liệu / điều kiện chính | Expected Result | Kỹ thuật |
|---|---|---|---|---|
| TC_JU_01 | Đăng nhập hợp lệ | admin / Admin@123 | Trả về User admin | EP |
| TC_JU_02 | Username đăng nhập rỗng | username = "" | IllegalArgumentException | Negative |
| TC_JU_03 | Đăng nhập tài khoản bị khóa | lockeduser / Lock@123 | IllegalStateException | EP |
| TC_JU_04 | Đăng ký hợp lệ | newuser, email mới, mật khẩu hợp lệ và xác nhận trùng | Tạo User mới | EP |
| TC_JU_05 | Username ngắn hơn giới hạn | abc (3 ký tự) | IllegalArgumentException | BVA |
| TC_JU_06 | Tạo sản phẩm hợp lệ | sp005, giá 150000, SL 10, Phu kien | Tạo sản phẩm; mã chuẩn hóa SP005 | EP |
| TC_JU_07 | Tạo sản phẩm trùng mã | SP001 đã tồn tại | Từ chối tạo; báo lỗi trùng mã | Negative |
| TC_JU_08 | Giá sản phẩm bằng 0 | price = 0 | IllegalArgumentException | BVA |
| TC_JU_09 | Số lượng tại giới hạn trên | quantity = 10000 | Chấp nhận sản phẩm | BVA |
| TC_JU_10 | Tìm danh mục không phân biệt hoa thường | keyword = PHU KIEN | Trả về sản phẩm phù hợp | EP |
| TC_JU_11 | Tính tiền số lượng 4 | 100000 × 4, không coupon | 400000 | BVA |
| TC_JU_12 | Tính tiền số lượng 5 | 100000 × 5, không coupon | 475000 | BVA |
| TC_JU_13 | Tính tiền số lượng 10 | 100000 × 10, không coupon | 900000 | BVA |
| TC_JU_14 | SALE10 đạt ngưỡng và chạm mức giảm tối đa | 2000000 × 10, SALE10 | 17900000 | EP/BVA |
| TC_JU_15 | VIP50K dưới ngưỡng sau giảm số lượng | 100000 × 5, VIP50K | 475000; không áp coupon | BVA/Negative |
| TC_JU_16 | Đăng nhập username null | username = null | Từ chối bằng IllegalArgumentException | Negative |
| TC_JU_17 | Đăng nhập password rỗng | password = "" | Từ chối đăng nhập | Negative |
| TC_JU_18 | Đăng nhập username không tồn tại | unknown / bất kỳ mật khẩu | Từ chối đăng nhập | EP |
| TC_JU_19 | Đăng nhập sai mật khẩu | admin / Wrong123 | Từ chối đăng nhập | Negative |
| TC_JU_20 | Đăng ký username dưới 4 ký tự | 3 ký tự | Từ chối đăng ký | BVA |
| TC_JU_21 | Đăng ký username đúng biên dưới | 4 ký tự hợp lệ | Chấp nhận nếu chưa trùng | BVA |
| TC_JU_22 | Đăng ký username vượt 20 ký tự | 21 ký tự | Từ chối đăng ký | BVA |
| TC_JU_23 | Đăng ký email không hợp lệ | email thiếu định dạng hợp lệ | Từ chối đăng ký | Negative |
| TC_JU_24 | SALE10 dưới ngưỡng sau giảm số lượng | 100000 × 5, SALE10 | 475000; không áp coupon | BVA/Negative |
| TC_JU_25 | Đăng ký mật khẩu thiếu chữ hoa | Mật khẩu chỉ chữ thường và số | Từ chối đăng ký | Negative |
| TC_JU_26 | Đăng ký mật khẩu thiếu chữ số | Mật khẩu chỉ chữ và không có số | Từ chối đăng ký | Negative |
| TC_JU_27 | Xác nhận mật khẩu không khớp | password khác confirmPassword | Từ chối đăng ký | Negative |
| TC_JU_28 | Tạo sản phẩm tên ngắn hơn 3 ký tự | name = ab | Từ chối tạo | BVA |
| TC_JU_29 | Tạo sản phẩm giá âm | price < 0 | Từ chối tạo | Negative |
| TC_JU_30 | Tạo sản phẩm giá vượt 1 tỷ | price = 1000000001 | Từ chối tạo | BVA |
| TC_JU_31 | Tạo sản phẩm số lượng âm | quantity = -1 | Từ chối tạo | BVA |
| TC_JU_32 | Tạo sản phẩm số lượng vượt 10000 | quantity = 10001 | Từ chối tạo | BVA |
| TC_JU_33 | Tìm kiếm với keyword rỗng | keyword = "" | Trả về toàn bộ sản phẩm | EP |
| TC_JU_34 | Xóa sản phẩm không tồn tại | ID không có trong danh sách | Trả về false | Negative |
| TC_JU_35 | Mã coupon không hợp lệ | coupon = INVALID | IllegalArgumentException | Negative |

### Kết quả chạy JUnit thực tế

Lần chạy gần nhất được ghi nhận: **35 tests, 33 passed, 2 failed, 0 errors, 0 skipped**.

| Test case lỗi | Expected | Actual | Kết quả |
|---|---|---|---|
| TC_JU_15 — VIP50K dưới ngưỡng | 475000 | 425000 | FAIL |
| TC_JU_24 — SALE10 dưới ngưỡng | 475000 | 427500 | FAIL |

Các test còn lại trong lần chạy JUnit không có failure theo tổng kết Maven. Hai lỗi liên quan điều kiện coupon phải xét số tiền sau giảm giá số lượng (`afterBulk`).

## 2. TestNG — Servlet / Integration Test

Phạm vi: LoginServlet, RegisterServlet, ProductServlet. Group sử dụng: `smoke` và `regression`.

| Mã TC | Nội dung kiểm thử | Điều kiện / dữ liệu | Expected Result | Group |
|---|---|---|---|---|
| TC_TN_01 | Đăng nhập hợp lệ | admin / Admin@123 | Redirect /products; lưu currentUser trong session | smoke |
| TC_TN_02 | Đăng nhập sai mật khẩu | admin / Wrong123 | Không tạo session đăng nhập; hiển thị lỗi | smoke |
| TC_TN_03 | Đăng nhập tài khoản bị khóa | lockeduser / Lock@123 | Từ chối đăng nhập | smoke |
| TC_TN_04 | Đăng ký hợp lệ | Username/email mới; mật khẩu hợp lệ | Tạo tài khoản và redirect /login?registered=true | regression |
| TC_TN_05 | Đăng ký username không hợp lệ | Username ngắn hơn 4 ký tự | Từ chối và hiển thị lỗi | regression |
| TC_TN_06 | GET /products khi chưa đăng nhập | Session không có currentUser | Redirect /login | smoke |
| TC_TN_07 | Thêm sản phẩm hợp lệ | Mã mới; giá > 0; SL 0–10000 | Tạo sản phẩm thành công | regression |
| TC_TN_08 | Thêm sản phẩm trùng mã | Mã SP001 đã tồn tại | Từ chối và thông báo lỗi | regression |
| TC_TN_09 | POST sản phẩm với giá không hợp lệ | price = 0 | Không tạo sản phẩm; trả thông báo lỗi | regression |
| TC_TN_10 | POST sản phẩm khi đã đăng nhập | Session có currentUser; dữ liệu hợp lệ | Cho phép xử lý yêu cầu | regression |
| TC_TN_11 | POST /products khi chưa đăng nhập | Session không có currentUser | Redirect /login | regression |

### Kết quả chạy TestNG thực tế

Lần chạy đầy đủ gần nhất: **11 tests, 10 passed, 1 failed, 0 errors, 0 skipped**. Lần chạy riêng group `smoke` có 4 tests và 0 failure; đây là tập con, **không cộng thêm** vào tổng 11 tests của TestNG.

| Test case lỗi | Expected | Actual | Kết quả |
|---|---|---|---|
| TC_TN_11 — POST sản phẩm khi chưa đăng nhập | Redirect /login | Mock response không nhận lệnh redirect | FAIL |

## 3. Selenium — End-to-End UI Automation

Phạm vi: giao diện đăng nhập, truy cập sản phẩm, tìm kiếm, thêm/cập nhật/xóa sản phẩm và đăng xuất. Chạy bằng Chrome WebDriver trên localhost:8080.

| Mã TC | Nội dung kiểm thử | Các bước chính | Expected Result |
|---|---|---|---|
| TC_SE_01 | Hiển thị trang đăng nhập | Mở /login | Có ô username, password và nút đăng nhập |
| TC_SE_02 | Đăng nhập sai | Nhập thông tin sai và submit | Hiển thị lỗi; không vào trang sản phẩm |
| TC_SE_03 | Đăng nhập thành công | Nhập admin / Admin@123 | Vào /products và hiển thị danh sách |
| TC_SE_04 | Truy cập sản phẩm khi chưa đăng nhập | Mở trực tiếp /products ở phiên chưa đăng nhập | Chuyển về /login |
| TC_SE_05 | Tìm sản phẩm | Đăng nhập; tìm theo mã SP001 | Hiển thị sản phẩm phù hợp |
| TC_SE_06 | Thêm sản phẩm hợp lệ | Nhập mã mới, tên, giá, số lượng, danh mục | Thông báo thành công; sản phẩm xuất hiện |
| TC_SE_07 | Xóa sản phẩm | Tạo sản phẩm kiểm thử rồi xóa | Sản phẩm không còn trong danh sách |
| TC_SE_08 | Đăng xuất | Nhấn Đăng xuất | Trở về trang đăng nhập; phiên đăng nhập kết thúc |
| TC_SE_09 | Đăng nhập lại sau đăng xuất | Đăng xuất rồi mở /products trực tiếp | Bị chuyển về /login |
| TC_SE_10 | Cập nhật sản phẩm qua form sửa | Mở form sửa; thay đổi thông tin và lưu | Thông tin sản phẩm được cập nhật |
| TC_SE_11 | Tìm kiếm không có kết quả | Nhập từ khóa không tồn tại | Không hiển thị sản phẩm khớp; trang vẫn hoạt động |

### Kết quả chạy Selenium thực tế

Lần chạy gần nhất: **11 tests, 10 passed, 1 failed, 0 errors, 0 skipped**.

| Test case lỗi | Expected | Actual | Kết quả |
|---|---|---|---|
| TC_SE_10 — Cập nhật sản phẩm | Cập nhật thành công | Hiển thị lỗi mã sản phẩm đã tồn tại: SPU1598 | FAIL |

Chrome/Selenium có hiển thị cảnh báo tương thích CDP trong log. Cảnh báo này được ghi nhận riêng; failure của TC_SE_10 là thông báo trùng mã sản phẩm.

## 4. Tổng kết kết quả kiểm thử

| Bộ kiểm thử | Tổng số test | Passed | Failed | Errors | Skipped |
|---|---:|---:|---:|---:|---:|
| JUnit 5 | 35 | 33 | 2 | 0 | 0 |
| TestNG (đầy đủ) | 11 | 10 | 1 | 0 | 0 |
| Selenium | 11 | 10 | 1 | 0 | 0 |
| **Tổng** | **57** | **53** | **4** | **0** | **0** |

> Không cộng 4 test của lần chạy riêng group TestNG smoke vào tổng, vì chúng nằm trong bộ TestNG đầy đủ 11 test.

## 5. Test Defect Log

| Defect ID | Test Case | Mô tả | Kết quả quan sát |
|---|---|---|---|
| BUG-001 | TC_JU_15 | VIP50K vẫn giảm 50000 khi afterBulk thấp hơn 500000 | Expected 475000, Actual 425000 |
| BUG-002 | TC_JU_24 | SALE10 vẫn giảm coupon khi afterBulk thấp hơn 500000 | Expected 475000, Actual 427500 |
| BUG-003 | TC_TN_11 | POST /products khi chưa đăng nhập không thực hiện redirect trong test | Expected redirect /login, mock không nhận redirect |
| BUG-004 | TC_SE_10 | Cập nhật sản phẩm bị báo mã sản phẩm đã tồn tại | Actual: Ma san pham da ton tai: SPU1598 |

Các defect trên được ghi nhận từ kết quả chạy; tài liệu này không tự xác nhận lỗi đã được sửa. Chỉ chuyển trạng thái sang Fixed/Verified sau khi sửa và chạy kiểm thử xác nhận thành công.

## 6. Gen AI + RAG và kỹ thuật thiết kế

1. **Knowledge source:** `BUSINESS_RULES.md` là nguồn quy tắc nghiệp vụ cho đăng nhập, đăng ký, sản phẩm và giảm giá.
2. **Grounding:** Đưa nội dung quy tắc liên quan vào ngữ cảnh Gen AI trước khi tạo test case; mỗi expected result cần đối chiếu với quy tắc nguồn.
3. **Equivalence Partitioning (EP):** Chia dữ liệu thành nhóm hợp lệ/không hợp lệ, ví dụ tài khoản hoạt động và tài khoản bị khóa.
4. **Boundary Value Analysis (BVA):** Kiểm tra biên username 4–20 ký tự, password 6–20 ký tự, quantity 0–10000, số lượng mua 4/5/10 và ngưỡng coupon 500000.
5. **Negative Testing:** Kiểm tra dữ liệu rỗng, sai mật khẩu, username/email trùng, giá không hợp lệ, mã sản phẩm trùng và coupon không hợp lệ.
6. **Evidence:** Lưu log Maven và ảnh chụp kết quả từng bộ test. Kết quả trong tài liệu được cập nhật theo log chạy thực tế; không xem expected result là bằng chứng PASS.
