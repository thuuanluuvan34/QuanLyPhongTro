# Quản Lý Phòng Trọ – bản cải tiến

## Cách mở
1. Giải nén file zip.
2. Android Studio → **File ▸ Open** → chọn thư mục `Quan_Ly_Phong_tro_1-master`.
3. Chờ Gradle Sync xong (cần internet lần đầu) rồi bấm **Run ▶**.

Cấu hình Gradle (AGP 9.4.1, Gradle 9.6) giữ nguyên như project gốc, vì vậy cần Android Studio bản mới
tương thích AGP 9.x. Không thêm thư viện ngoài nào.

## Có gì mới
- Giao diện sáng, thống nhất màu/thẻ/nút; đăng nhập thiết kế lại; icon ứng dụng.
- Dashboard chủ trọ: thẻ thống kê nhanh + khung "Cần chú ý" (hóa đơn chưa thu, hợp đồng sắp hết hạn).
- Biểu đồ cột doanh thu theo tháng (đã thu / chưa thu) trong màn Tài Chính & Lợi Nhuận.
- Ghi số điện: chọn phòng, tự điền chỉ số cũ, xem trước kWh và thành tiền (bậc thang EVN hoặc đơn giá riêng).
- Tạo hóa đơn: tự điền tiền phòng và tiền điện của tháng, xem trước tổng.
- Xuất hóa đơn PDF và chia sẻ (Zalo, Gmail, …).
- Nhắc việc: thông báo hằng ngày khoảng 8:00 (Android 13+ sẽ xin quyền thông báo).
- Tìm kiếm phòng, chọn trạng thái phòng bằng danh sách, hộp thoại xác nhận khi xóa.
- Việt hóa thông báo; ẩn mã PIN 2FA mặc định khỏi màn hình; sửa hóa đơn bị nhân đôi khi phòng có nhiều khách.
