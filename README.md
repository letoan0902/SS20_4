# SS20_4 E-learning Security

Module này triển khai đăng nhập, làm mới token, logout, thống kê tiến độ học tập bằng Stream API và nhận chứng chỉ qua OpenFeign.

## Tài khoản mẫu

Email: `student@example.com`

Mật khẩu: `123456`

## Cấu hình database

Mặc định ứng dụng dùng MySQL:

`jdbc:mysql://localhost:3306/elearning`

Có thể đổi bằng biến môi trường `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.

## Cơ chế chặn token đã logout ở Filter

Khi đăng nhập, refresh token được lưu vào bảng `student_tokens`. Access token được cấp kèm claim `tokenId`, trỏ tới bản ghi refresh token của phiên đó.

`JwtAuthenticationFilter` kiểm tra access token theo hai lớp. Lớp đầu xác thực chữ ký, issuer, hạn dùng và loại token. Lớp sau truy vấn database bằng `tokenId` và `studentId`, chỉ cho qua nếu bản ghi StudentToken còn `is_revoked = false` và `is_expired = false`.

Khi logout, hệ thống dùng Stream API duyệt toàn bộ token còn hiệu lực của sinh viên và cập nhật `is_revoked = true`. Vì Filter luôn đối soát database, access token cũ dù còn hạn vẫn bị từ chối 401 sau logout.

## OpenFeign

Mặc định `CertificateClient` gọi `https://jsonplaceholder.typicode.com/posts` để giả lập mock API. Có thể đổi sang endpoint mockapi.io bằng `CERTIFICATE_SERVICE_URL` và `CERTIFICATE_SERVICE_PATH`.

## Chạy test nhanh

Chạy ứng dụng rồi mở file `elearning-flow.http` để test các luồng đăng nhập, xem tiến độ, nhận chứng chỉ, đăng xuất và dùng lại access token cũ.
