# BUG REPORT — MINI SHOP SERVLET/JSP

**Nguồn phát hiện:** kết quả thực thi JUnit 5, TestNG và Selenium.  
**Quy tắc đối chiếu:** `BUSINESS_RULES.md`.  
**Danh sách test case:** [testcase.md](testcase.md) · **Tổng kết chạy:** [test-report.md](test-report.md)

## 1. Tổng hợp lỗi

| Bug ID | Test Case | Tiêu đề | Expected | Actual | Trạng thái |
|---|---|---|---|---|---|
| BUG-001 | TC_JU_15 | VIP50K áp dụng khi afterBulk chưa đạt ngưỡng | Không giảm thêm; 475000 | 425000 | Open |
| BUG-002 | TC_JU_24 | SALE10 áp dụng khi afterBulk chưa đạt ngưỡng | Không giảm thêm; 475000 | 427500 | Open |
| BUG-003 | TC_TN_11 | POST /products chưa đăng nhập không redirect trong test | Redirect /login | Mock response không nhận lệnh redirect | Open |
| BUG-004 | TC_SE_10 | Cập nhật sản phẩm qua form sửa không thành công | Cập nhật dữ liệu sản phẩm | Báo mã sản phẩm đã tồn tại: SPU1598 | Open |

> Trạng thái Open nghĩa là lỗi đã được ghi nhận trong lần chạy được cung cấp; tài liệu này không xác nhận lỗi đã được sửa.

## 2. BUG-001 — VIP50K áp dụng sai ngưỡng sau giảm số lượng

| Mục | Nội dung |
|---|---|
| Test Case | TC_JU_15 |
| Quy tắc liên quan | BR-DISC-03 — Coupon chỉ áp dụng khi afterBulk >= 500000 |
| Dữ liệu kiểm thử | unitPrice = 100000; quantity = 5; coupon = VIP50K |
| Expected Result | Tổng trước coupon sau giảm số lượng là 475000; không áp dụng VIP50K; giá cuối 475000 |
| Actual Result | Giá cuối 425000 |
| Mức độ đề xuất | Cao |

**Các bước tái hiện**
1. Chạy JUnit: `mvn test -Pjunit`.
2. Mở kết quả của TC_JU_15.
3. Đối chiếu giá mong đợi 475000 với giá thực tế 425000.

**Ghi chú:** kết quả cho thấy coupon được trừ 50000 dù afterBulk dưới 500000. Chỉ log hiện có được dùng làm căn cứ; chưa kết luận dòng code gây ra lỗi.

## 3. BUG-002 — SALE10 áp dụng sai ngưỡng sau giảm số lượng

| Mục | Nội dung |
|---|---|
| Test Case | TC_JU_24 |
| Quy tắc liên quan | BR-DISC-03 — SALE10 chỉ áp dụng khi afterBulk >= 500000 |
| Dữ liệu kiểm thử | unitPrice = 100000; quantity = 5; coupon = SALE10 |
| Expected Result | afterBulk = 475000; không áp dụng SALE10; giá cuối 475000 |
| Actual Result | Giá cuối 427500 |
| Mức độ đề xuất | Cao |

**Các bước tái hiện**
1. Chạy JUnit: `mvn test -Pjunit`.
2. Mở kết quả của TC_JU_24.
3. Đối chiếu giá mong đợi 475000 với giá thực tế 427500.

**Ghi chú:** kết quả cho thấy SALE10 giảm thêm 10% dù afterBulk dưới 500000. Chưa kết luận nguyên nhân ở mức code khi chưa kiểm tra source và log chi tiết.

## 4. BUG-003 — POST /products chưa đăng nhập không redirect trong TestNG

| Mục | Nội dung |
|---|---|
| Test Case | TC_TN_11 |
| Quy tắc liên quan | BR-PROD-01 — GET và POST /products yêu cầu currentUser trong session; chưa đăng nhập phải redirect /login |
| Điều kiện kiểm thử | Gửi POST /products với session không có currentUser |
| Expected Result | Response gọi redirect /login; không xử lý thay đổi sản phẩm |
| Actual Result | Mock response không nhận lệnh redirect; test thất bại do không có tương tác redirect được mong đợi |
| Mức độ đề xuất | Cao |

**Các bước tái hiện**
1. Chạy TestNG đầy đủ: `mvn test -Ptestng`.
2. Mở kết quả TC_TN_11.
3. Kiểm tra assertion redirect /login.

**Giới hạn bằng chứng:** log đã cung cấp xác nhận mock không nhận lệnh redirect. Không suy diễn rằng dữ liệu thật đã bị thay đổi nếu log không chứng minh điều đó.

## 5. BUG-004 — Cập nhật sản phẩm qua giao diện báo mã đã tồn tại

| Mục | Nội dung |
|---|---|
| Test Case | TC_SE_10 |
| Quy tắc liên quan | BR-PROD-02 — cập nhật được phép giữ nguyên mã của chính sản phẩm đó |
| Điều kiện kiểm thử | Mở form sửa sản phẩm và lưu thay đổi |
| Expected Result | Lưu cập nhật thành công; thông tin mới được hiển thị |
| Actual Result | Hiển thị lỗi `Ma san pham da ton tai: SPU1598` |
| Mức độ đề xuất | Cao |

**Các bước tái hiện**
1. Chạy Selenium: `mvn test -Pselenium`.
2. Mở kết quả TC_SE_10.
3. Kiểm tra thông báo thực tế so với Expected Result.

**Ghi chú:** hiện có thông báo mã sản phẩm trùng từ lần chạy. Chưa xác định nguyên nhân gốc chỉ từ thông báo này; cần đối chiếu request form và tham số servlet nếu muốn kết luận.

## 6. Theo dõi sau khi sửa

| Bug ID | Trạng thái hiện tại | Điều kiện đóng lỗi |
|---|---|---|
| BUG-001 | Open | Sửa logic coupon và chạy lại TC_JU_15 đạt PASS |
| BUG-002 | Open | Sửa logic coupon và chạy lại TC_JU_24 đạt PASS |
| BUG-003 | Open | Bổ sung/đảm bảo kiểm tra đăng nhập cho POST và chạy lại TC_TN_11 đạt PASS |
| BUG-004 | Open | Sửa nguyên nhân sau khi xác minh và chạy lại TC_SE_10 đạt PASS |

Không chuyển sang Fixed/Verified khi chưa có kết quả chạy lại và bằng chứng tương ứng.
