# TÀI LIỆU TEST CASE (`testcase.md`)

> Dự án: Mini Shop Servlet/JSP.
> Nguồn nghiệp vụ: `BUSINESS_RULES.md`.
> Test case được thiết kế dựa trên các quy tắc nghiệp vụ đã cung cấp cho Gen AI làm ngữ cảnh (RAG/context grounding), kết hợp Equivalence Partitioning (EP), Boundary Value Analysis (BVA) và Negative Testing.
>
> **Lưu ý kết quả:** Trạng thái bên dưới phản ánh lần chạy JUnit 5 thực tế ngày 09/12/2026, trước khi sửa lỗi coupon. TestNG và Selenium chưa được chạy nên để `Not Run`, không tự đánh dấu Pass.

---

## 1. Phần JUnit 5 — Unit Test (Tầng `Service`)

Phạm vi: `AuthService`, `ProductService`, `DiscountService`.

| Mã TC | Tên Test Case | Class / Method đích | Kỹ thuật | Input | Expected Result | Actual Result / Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | Đăng nhập với tài khoản hợp lệ | `AuthService.login` | EP – hợp lệ | `admin / Admin@123` | Trả về User có username `admin` | Trả về User `admin` – **PASS** |
| TC_JU_02 | Đăng nhập với username rỗng | `AuthService.login` | Negative Testing | `"" / Admin@123` | Ném `IllegalArgumentException` | Đúng ngoại lệ – **PASS** |
| TC_JU_03 | Đăng nhập tài khoản bị khóa | `AuthService.login` | EP – không hợp lệ | `lockeduser / Lock@123` | Ném `IllegalStateException` | Đúng ngoại lệ – **PASS** |
| TC_JU_04 | Đăng ký tài khoản hợp lệ | `AuthService.register` | EP – hợp lệ | `newuser, new@example.com, Newpass1, Newpass1` | Tạo User mới với username `newuser` | Tạo User thành công – **PASS** |
| TC_JU_05 | Đăng ký username ngắn hơn 4 ký tự | `AuthService.register` | BVA / Negative Testing | `abc, new@example.com, Newpass1, Newpass1` | Ném `IllegalArgumentException` | Đúng ngoại lệ – **PASS** |
| TC_JU_06 | Tạo sản phẩm hợp lệ và chuẩn hóa mã | `ProductService.create` | EP – hợp lệ | `sp005, Ban di chuot, 150000, 10, Phu kien` | Tạo sản phẩm, mã được chuẩn hóa thành `SP005` | Tạo thành công, mã `SP005` – **PASS** |
| TC_JU_07 | Tạo sản phẩm trùng mã | `ProductService.create` | Negative Testing | Mã `SP001` đã tồn tại | Ném `IllegalArgumentException` | Đúng ngoại lệ – **PASS** |
| TC_JU_08 | Tạo sản phẩm có giá bằng 0 | `ProductService.create` | BVA / Negative Testing | `SP005, San pham moi, 0, 10, Phu kien` | Ném `IllegalArgumentException` vì giá phải lớn hơn 0 | Đúng ngoại lệ – **PASS** |
| TC_JU_09 | Tạo sản phẩm với số lượng tối đa | `ProductService.create` | BVA | `SP005, San pham moi, 100000, 10000, Phu kien` | Tạo sản phẩm với quantity = 10000 | Tạo thành công – **PASS** |
| TC_JU_10 | Tìm kiếm danh mục không phân biệt hoa thường | `ProductService.search` | EP | Từ khóa `PHU KIEN` | Tìm thấy 2 sản phẩm thuộc danh mục Phu kien | Tìm thấy 2 sản phẩm – **PASS** |
| TC_JU_11 | Tính giá với số lượng 4, không giảm giá số lượng | `DiscountService.calculateFinalPrice` | BVA – ngay dưới mốc 5 | `unitPrice=100000, quantity=4, coupon=null` | 400000 | 400000 – **PASS** |
| TC_JU_12 | Tính giá với số lượng 5, giảm 5% | `DiscountService.calculateFinalPrice` | BVA – mốc 5 | `unitPrice=100000, quantity=5, coupon=null` | 475000 | 475000 – **PASS** |
| TC_JU_13 | Tính giá với số lượng 10, giảm 10% | `DiscountService.calculateFinalPrice` | BVA – mốc 10 | `unitPrice=100000, quantity=10, coupon=null` | 900000 | 900000 – **PASS** |
| TC_JU_14 | Áp dụng SALE10 với mức giảm coupon tối đa | `DiscountService.calculateFinalPrice` | EP | `unitPrice=2000000, quantity=10, coupon=SALE10` | 17900000 (sau giảm số lượng còn 18000000, coupon giảm tối đa 100000) | 17900000 – **PASS** |
| TC_JU_15 | VIP50K không được áp dụng khi afterBulk dưới 500000 | `DiscountService.calculateFinalPrice` | BVA / Negative Testing | `unitPrice=100000, quantity=5, coupon=VIP50K` | 475000; không áp dụng coupon vì afterBulk = 475000 | Thực tế 425000; coupon vẫn giảm 50000 – **FAIL** |

**Tổng kết lần chạy JUnit ban đầu (09/12/2026):** 15 tests, 14 passed, 1 failed, 0 errors, 0 skipped. Maven báo `BUILD FAILURE` do TC_JU_15. Lỗi được ghi nhận tại mục Test Defect Log bên dưới.

---

## 2. Phần TestNG — Servlet / Integration & Group Test (Tầng `Servlet`)

Phạm vi theo yêu cầu: `LoginServlet`, `RegisterServlet`, `ProductServlet`; cần xác minh các test được gắn group, trong đó có group `smoke`.

| Mã TC | Tên Test Case | Class / Method đích | Group | Input | Expected Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_TN_01 | Đăng nhập hợp lệ | `LoginServlet.doPost` | `smoke` | `admin / Admin@123` | Chuyển hướng đến `/products` | Not Run |
| TC_TN_02 | Đăng nhập sai mật khẩu | `LoginServlet.doPost` | `smoke` | `admin / Wrong123` | Không đăng nhập; hiển thị thông báo lỗi | Not Run |
| TC_TN_03 | Đăng nhập với tài khoản bị khóa | `LoginServlet.doPost` | `smoke` | `lockeduser / Lock@123` | Từ chối đăng nhập | Not Run |
| TC_TN_04 | Đăng ký tài khoản hợp lệ | `RegisterServlet.doPost` | `regression` | Username mới, email hợp lệ, mật khẩu hợp lệ và xác nhận trùng khớp | Tạo tài khoản và chuyển đến trang đăng nhập | Not Run |
| TC_TN_05 | Đăng ký với username không hợp lệ | `RegisterServlet.doPost` | `regression` | Username ngắn hơn 4 ký tự | Từ chối đăng ký và hiển thị lỗi | Not Run |
| TC_TN_06 | Truy cập danh sách sản phẩm khi chưa đăng nhập | `ProductServlet.doGet` | `smoke` | Session không có `currentUser` | Chuyển hướng đến `/login` | Not Run |
| TC_TN_07 | Tạo sản phẩm với dữ liệu hợp lệ | `ProductServlet.doPost` | `regression` | Mã mới, tên hợp lệ, giá > 0, số lượng 0–10000, danh mục hợp lệ | Tạo sản phẩm thành công | Not Run |
| TC_TN_08 | Tạo sản phẩm với mã đã tồn tại | `ProductServlet.doPost` | `regression` | Mã sản phẩm `SP001` | Từ chối tạo sản phẩm và thông báo lỗi | Not Run |

> Các TC TestNG trên là danh sách thiết kế theo yêu cầu nghiệp vụ. Cần đối chiếu với cách mock request/response, URL mapping và group thực tế trong source trước khi triển khai và chạy; chưa ghi nhận kết quả thực thi.

---

## 3. Phần Selenium — E2E UI Automation Test

Phạm vi triển khai: giao diện đăng nhập, phân quyền truy cập trang sản phẩm, tìm kiếm, thêm/xóa sản phẩm và đăng xuất. Test chạy bằng JUnit 5 + Selenium WebDriver, Chrome headless, tại `http://localhost:8080`.

| Mã TC | Tên Test Case | Các bước thực hiện | Expected Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | Kiểm tra hiển thị trang đăng nhập | Mở `/login`; kiểm tra username, password và nút đăng nhập | Các thành phần hiển thị | Not Run |
| TC_SE_02 | Đăng nhập sai thông tin | Nhập tài khoản không tồn tại và mật khẩu sai | Hiển thị thông báo lỗi | Not Run |
| TC_SE_03 | Đăng nhập thành công | Nhập `admin / Admin@123` và bấm đăng nhập | Chuyển sang `/products`, hiển thị tên admin và bảng sản phẩm | Not Run |
| TC_SE_04 | Khách chưa đăng nhập truy cập sản phẩm | Mở trực tiếp `/products` khi chưa có session | Chuyển hướng về `/login` | Not Run |
| TC_SE_05 | Tìm kiếm sản phẩm theo mã | Đăng nhập, tìm từ khóa `SP001` | Hiển thị dòng sản phẩm có mã SP001 | Not Run |
| TC_SE_06 | Thêm sản phẩm hợp lệ | Nhập mã duy nhất, tên, giá, số lượng và danh mục; bấm lưu | Thông báo thành công và sản phẩm xuất hiện | Not Run |
| TC_SE_07 | Xóa sản phẩm | Tạo sản phẩm kiểm thử, bấm xóa sản phẩm vừa tạo | Dòng sản phẩm biến mất khỏi bảng | Not Run |
| TC_SE_08 | Đăng xuất | Đăng nhập và bấm Đăng xuất | Quay về trang đăng nhập | Not Run |

**File triển khai:** `src/test/java/com/demo/selenium/MiniShopSeleniumTest.java`.

**Điều kiện chạy:** Khởi động ứng dụng tại cổng 8080; máy cần có Google Chrome. Selenium Manager sẽ tự xử lý ChromeDriver nếu môi trường cho phép tải driver. Kết quả chỉ chuyển sang PASS sau khi chạy Maven và xác nhận báo cáo test.

> Lưu ý: Bộ Selenium hiện triển khai 8 test case ở trên. Chức năng cập nhật sản phẩm chưa đưa vào bộ test vì form JSP đang gửi hidden field tên `productId`, trong khi `ProductServlet` đọc tham số `id`; cần sửa mapping này trước khi tự động hóa cập nhật.
---

## 4. TEST DEFECT LOG — NHẬT KÝ LỖI

| Defect ID | Test Case | Mô tả lỗi | Mức độ | Trạng thái |
| :--- | :--- | :--- | :--- | :--- |
| BUG-001 | TC_JU_15 | Coupon VIP50K vẫn được áp dụng khi số tiền sau giảm giá số lượng (`afterBulk`) chỉ còn 475000, thấp hơn ngưỡng 500000. Expected = 475000, Actual = 425000. | Medium | Đã tái hiện; chờ xác nhận sau sửa |

### Chi tiết BUG-001

- **Module:** `DiscountService`.
- **Phương thức:** `calculateFinalPrice(double unitPrice, int quantity, String couponCode)`.
- **Dữ liệu kiểm thử:** `unitPrice=100000`, `quantity=5`, `couponCode=VIP50K`.
- **Kết quả tính trước coupon:** `500000 × (1 - 5%) = 475000`.
- **Điều kiện nghiệp vụ:** Chỉ áp dụng coupon khi số tiền sau giảm giá số lượng (`afterBulk`) từ 500000 trở lên.
- **Nguyên nhân đã xác định:** Code ban đầu dùng `subtotal >= MIN_ORDER_FOR_COUPON` thay vì kiểm tra `afterBulk`.
- **Cách sửa đề xuất:** Đổi điều kiện kiểm tra cho cả `SALE10` và `VIP50K` thành `afterBulk >= MIN_ORDER_FOR_COUPON`.
- **Kết quả kiểm thử ban đầu:** FAIL — Expected 475000, Actual 425000.
- **Kiểm thử xác nhận sau sửa:** Chưa thực hiện. Chỉ chuyển BUG-001 sang trạng thái Fixed/Verified và TC_JU_15 sang PASS sau khi chạy lại test thành công.

---

## 5. GHI CHÚ THIẾT KẾ TEST CASE — GEN AI + RAG

1. **Nguồn tri thức (Knowledge Source):** `BUSINESS_RULES.md` chứa các quy tắc đăng nhập, đăng ký, sản phẩm và giảm giá.
2. **Cách sử dụng ngữ cảnh:** Truy xuất/đưa các quy tắc liên quan từ tài liệu vào ngữ cảnh Gen AI trước khi yêu cầu tạo test case. Test case cần liên kết với quy tắc nguồn, không tự suy diễn thêm nghiệp vụ.
3. **Kỹ thuật kiểm thử:**
   - **Equivalence Partitioning (EP):** Chia dữ liệu hợp lệ và không hợp lệ, ví dụ tài khoản hợp lệ/tài khoản bị khóa.
   - **Boundary Value Analysis (BVA):** Kiểm tra các mốc như username 4–20 ký tự, số lượng mua 4/5/10, ngưỡng coupon 500000.
   - **Negative Testing:** Kiểm tra dữ liệu rỗng, mã sản phẩm trùng, giá bằng 0, thông tin đăng nhập sai.
4. **Xác nhận:** Kết quả Pass/Fail phải lấy từ lần chạy thực tế của JUnit, TestNG và Selenium. Không đánh dấu Pass chỉ dựa trên Expected Result.
