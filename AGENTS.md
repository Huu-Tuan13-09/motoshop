# Quy tắc dự án MotoShop
- Môi trường: chỉ tạo và sửa file trong `D:\2027\KTPM\detai`. Không cài phần mềm toàn cục, không sửa biến môi trường hệ thống, không ghi vào ổ C. Dùng JDK 22 có sẵn trên máy (đường dẫn nằm trong `env.bat`, không tải hay cài thêm JDK) và Maven (có sẵn hoặc ở `.tools\maven`), nạp bằng `env.bat`; kho thư viện Maven ở `.tools\m2-repo`. Không tạo `.venv`, không dùng Docker. CSDL mặc định là H2 lưu file trong `data/`, không cài MySQL. Git chỉ dùng `git config --local`.
- Stack: Java mức ngôn ngữ 17 (`maven.compiler.release=17`, chạy trên JDK 22), Spring Boot 3.3+, Spring MVC, Thymeleaf, Spring Data JPA, MySQL (dev: H2), Maven.
- Kiến trúc MVC: Controller chỉ nhận request, gọi Service/Facade, trả View. Không đặt nghiệp vụ trong Controller hoặc template.
- Design pattern đặt trong package `pattern.creational|structural|behavioral`, mỗi pattern có Javadoc ghi: tên pattern, vấn đề giải quyết, vai trò từng lớp.
- Mỗi pattern có unit test (JUnit 5, Mockito).
- Chỉ làm đúng giai đoạn được giao, không tự thêm pattern ngoài kế hoạch.
- Tiền tệ dùng BigDecimal. Giao diện tiếng Việt.
- Commit theo Conventional Commits; một pattern một commit kèm test.
- Sau mỗi giai đoạn: chạy `mvn test`, cập nhật README và docs.
