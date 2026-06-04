1. Phân tích đoạn code InsecureTokenService:
   - Lớp InsecureTokenService có nhiệm vụ:
     + Tạo JWT Access Token thông qua phương thức generateAccessToken().
     + Xác thực JWT thông qua phương thức validateToken().
     + Sử dụng thuật toán ký HS256.
     + Tạo khóa ký bằng phương thức getSigningKey().
2. Giải thích hai lỗ hổng bảo mật chính: HARDCODED_SECRET_KEY và ACCESS_TOKEN_EXPIRATION_DAYS và đưa ra kịch bản và hậu quả nghiêm trọng:
    - HARDCODED_SECRET_KEY:
      - Vấn đề: Secret Key được ghi trực tiếp trong mã nguồn:
      - Điều này vi phạm nguyên tắc bảo mật cơ bản vì:
        + Bất kỳ ai truy cập được source code đều có thể lấy được khóa.
        + Nếu repository Git bị lộ, secret cũng bị lộ.
        + Có thể bị trích xuất từ file .jar thông qua reverse-engineering.
        + Khóa có độ dài chưa đủ mạnh để chống brute-force.
      - Kẻ tấn công lấy được secret key, sau đó tự tạo JWT
      - Hậu quả:
        + Giả mạo tài khoản Admin.
        + Xem dữ liệu khách hàng.
        + Thay đổi thông tin tài khoản.
        + Đánh cắp dữ liệu tài chính.
    - ACCESS_TOKEN_EXPIRATION_DAYS:
      - Vấn đề: Token tồn tại tới 30 ngày
      - Giả sử:
        - Hacker đánh cắp token qua XSS.
        - Token bị lộ trong log.
        - Token bị chặn qua máy tính công cộng.
      - Token này vẫn hợp lệ trong 30 ngày
      - Kẻ tấn công có thể:
        - Truy cập hệ thống liên tục.
        - Thực hiện giao dịch giả mạo.
        - Thu thập dữ liệu người dùng.
      - Hậy quả:
        - Người dùng không biết tài khoản bị lợi dụng.
        - Hệ thống khó phát hiện.
        - Thiệt hại có thể kéo dài nhiều tuần.