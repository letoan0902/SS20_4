# Phân tích ngắn

Dự án cần xây dựng module bảo mật JWT cho hệ thống học trực tuyến và module thống kê tiến độ học tập. Dữ liệu chính gồm sinh viên, refresh token, khóa học và đăng ký khóa học. Access token dùng để truy cập API học tập, còn refresh token được lưu trong bảng StudentToken để kiểm soát việc làm mới và thu hồi phiên đăng nhập.

Khi đăng nhập thành công, hệ thống cấp access token sống 15 phút và refresh token sống 14 ngày. Refresh token được lưu vào database với trạng thái chưa thu hồi. JWT filter không chỉ kiểm tra chữ ký và thời hạn của access token mà còn truy vấn StudentToken theo tokenId trong access token để chặn các phiên đã bị logout.

API tiến độ lấy student từ Security Context, truy vấn danh sách Enrollment và dùng Stream API để lọc khóa học hoàn thành 100%, chuyển sang danh sách tên khóa học, đồng thời tính tổng số bài học đã hoàn thành. API nhận chứng chỉ kiểm tra tiến độ khóa học, nếu đủ điều kiện thì gọi CertificateClient bằng OpenFeign tới mock API cấp chứng chỉ.
