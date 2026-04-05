UseCase

ERD

Sequences Diagram
View list tourist

View Detailed Information of a Place

Make a Booking (Ticket or Room)

Admin Managing Tourist Places (CRUD)

Generate AI Travel Plan (Gemini Integration)






Ứng Dụng Du Lịch – Mô Tả Chức Năng
🧩 Tổng quan
Travel App là một hệ thống quản lý du lịch cơ bản, cho phép người dùng xem danh sách các địa điểm du lịch, xem chi tiết thông tin, đặt vé/phòng nghỉ (mô phỏng) và đặc biệt là tạo kế hoạch hành trình tự động bằng AI (Gemini).
 Quản trị viên có thể quản lý danh sách địa điểm, người dùng và các đơn đặt vé thông qua giao diện CRUD đơn giản.
Dự án này tập trung vào các chức năng CRUD cốt lõi và có một tính năng nâng cao duy nhất là tích hợp API Gemini để sinh kế hoạch du lịch tự động.

✈️ Chức năng cho Người dùng (User)
1. Xem danh sách địa điểm du lịch
Hiển thị danh sách các địa điểm đang có trong hệ thống.


Mỗi địa điểm bao gồm: tên, mô tả ngắn, hình ảnh, vị trí, giá vé, và đánh giá.


Mục đích: Giúp người dùng dễ dàng khám phá và lựa chọn điểm đến phù hợp.


2. Xem chi tiết địa điểm
Khi chọn một địa điểm, người dùng có thể xem thông tin chi tiết:


Mô tả đầy đủ


Hình ảnh


Vị trí bản đồ


Giá vé


Đánh giá trung bình


Mục đích: Cung cấp thông tin đầy đủ trước khi đặt vé hoặc lên kế hoạch.


3. Tìm kiếm địa điểm
Cho phép người dùng tìm kiếm theo tên, vị trí hoặc từ khóa.


Hỗ trợ lọc nhanh giúp trải nghiệm thân thiện hơn.


4. Đặt vé hoặc phòng nghỉ (mô phỏng)
Người dùng nhập thông tin đặt chỗ:


Họ tên


Ngày đi


Số người


Hệ thống lưu thông tin đặt chỗ và trả về xác nhận.


Lưu ý: không có cổng thanh toán, chỉ là mô phỏng quy trình đặt vé cơ bản.


5. Tạo kế hoạch hành trình bằng AI (Gemini)
Người dùng có thể yêu cầu Gemini lên lịch trình tự động, ví dụ:
 “Tôi muốn đi Đà Lạt 3 ngày cho 2 người.”


Hệ thống gọi Gemini API, và AI sẽ trả về gợi ý chi tiết theo từng ngày:


Ngày 1: Tham quan thác Datanla


Ngày 2: Dạo quanh trung tâm thành phố


Ngày 3: Thưởng thức ẩm thực địa phương


Kế hoạch được lưu lại và hiển thị cho người dùng.



⚙️ Chức năng cho Quản trị viên (Admin)
6. Đăng nhập / đăng xuất (Admin Login/Logout)
Quản trị viên đăng nhập bằng tài khoản riêng, có xác thực bằng JWT Token.


Sau khi đăng nhập, có thể truy cập các chức năng quản trị.


7. Quản lý địa điểm du lịch (CRUD)
Quản trị viên có thể:


Thêm địa điểm mới


Sửa thông tin địa điểm


Xóa địa điểm


Xem danh sách địa điểm hiện có


Các trường thông tin bao gồm: name, description, location, price, imageUrl, rating.


8. Quản lý người dùng
Xem danh sách người dùng đã đăng ký.


Khóa hoặc xóa tài khoản người dùng khi cần thiết.


Duy trì tính bảo mật và chất lượng người dùng của hệ thống.


9. Quản lý đơn đặt vé
Xem danh sách các đơn đặt chỗ của người dùng.


Xác nhận hoặc hủy đơn đặt.


Giúp theo dõi hoạt động và lịch sử đặt vé của người dùng.


