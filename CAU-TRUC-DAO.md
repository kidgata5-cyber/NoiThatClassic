# Cấu trúc Servlet – Service – DAO

Source Java nằm tại `src/main/java/vn/classic`.

```text
Giao diện JSP
    → Servlet (web): nhận dữ liệu, chọn màn hình hoặc chuyển trang
    → Service (service): kiểm tra nghiệp vụ và điều phối giao dịch
    → DAO (dao): chứa câu SQL và tham số truy vấn
    → Db (db): mở kết nối JDBC, quản lý PreparedStatement và giao dịch
    → SQL Server / NoiThatClassic
```

## Ví dụ đăng nhập

1. `WEB-INF/views/login.jsp` gửi tên đăng nhập và mật khẩu đến `/login`.
2. `web/LoginServlet.java` gọi `AccountService.login()`.
3. `service/AccountService.java` gọi `AccountDAO.findByUsername()`.
4. `dao/AccountDAO.java` tìm tài khoản bằng câu SQL có tham số.
5. `db/Db.java` mở kết nối và chạy `PreparedStatement`.
6. Service kiểm tra trạng thái tài khoản, mật khẩu băm và ánh xạ quyền.
7. Servlet lưu phiên đăng nhập rồi chuyển người dùng đến khu vực đúng quyền.

DAO không nhận mật khẩu dạng thô để kiểm tra đăng nhập. Việc băm và đối chiếu mật khẩu nằm trong service qua `security/Password.java`.

## Các lớp DAO

| File trong `dao` | Dữ liệu phụ trách |
| --- | --- |
| `AccountDAO.java` | Tài khoản, mật khẩu băm, hồ sơ và quyền |
| `CustomerDAO.java` | Hồ sơ khách hàng |
| `EmployeeDAO.java` | Hồ sơ nhân viên, chức vụ và cơ sở |
| `AddressDAO.java` | Địa chỉ và địa chỉ mặc định |
| `CategoryDAO.java` | Danh mục sản phẩm |
| `ProductDAO.java` | Sản phẩm, tìm kiếm, giá bán và tồn kho |
| `CartDAO.java` | Giỏ hàng và các dòng hàng |
| `OrderDAO.java` | Đơn hàng, chi tiết và lịch sử mua |
| `ReviewDAO.java` | Đánh giá và kiểm tra sản phẩm đã mua |
| `ReturnDAO.java` | Yêu cầu đổi trả |
| `InventoryDAO.java` | Phiếu nhập, chi tiết phiếu nhập và biến động kho |
| `RevenueDAO.java` | Báo cáo doanh thu, lợi nhuận và số liệu tổng quan |
| `BranchDAO.java` | Cơ sở cửa hàng |
| `ContactDAO.java` | Liên hệ và nội dung trả lời |
| `PasswordRecoveryDAO.java` | Yêu cầu khôi phục và mã dùng một lần |
| `AuditLogDAO.java` | Nhật ký hoạt động |
| `SettingDAO.java` | Cấu hình cửa hàng |
| `BackupDAO.java` | Lệnh SQL Server phục vụ sao lưu và khôi phục |

## Tìm service theo chức năng

| Service | Chức năng |
| --- | --- |
| `AccountService` | Đăng nhập, đăng ký, hồ sơ, địa chỉ, mật khẩu và nhật ký |
| `CatalogService` | Danh mục, danh sách và chi tiết sản phẩm |
| `OrderService` | Giỏ hàng, đặt hàng, trạng thái đơn, đánh giá và yêu cầu đổi trả |
| `ManagementService` | Quản lý tài khoản, sản phẩm, danh mục, kho, doanh thu và cấu hình |
| `CustomerService` | Cập nhật đồng bộ hồ sơ khách hàng và tài khoản |
| `BranchService` | Quản lý cơ sở |
| `ContactService` | Gửi liên hệ và ghi nội dung trả lời |
| `BackupService` | Kiểm tra tên file, lựa chọn bản sao lưu và trình tự khôi phục |
| `MediaService` | Kiểm tra, lưu và đọc ảnh sản phẩm |

## Giao dịch khi đặt hàng

`OrderService.checkout()` gọi `Db.transaction()`, sau đó truyền cùng một `Connection` cho các DAO để đọc giỏ, tạo đơn, ghi chi tiết, trừ tồn kho và ghi nhật ký. Toàn bộ các bước được commit cùng nhau; nếu có lỗi thì rollback. Các câu truy vấn khóa dòng được giữ để tránh bán vượt tồn khi nhiều người đặt cùng lúc.

Không tự mở kết nối mới trong một DAO đang được service truyền `Connection`, vì kết nối mới sẽ không thuộc giao dịch đó.

`db/Migrations.java` và `resources/migration.sql` vẫn phụ trách khởi tạo/nâng cấp cấu trúc database khi ứng dụng bắt đầu chạy. Đây là mã hạ tầng, tách khỏi SQL nghiệp vụ trong DAO.

Tên các servlet theo chức năng, URL, giao diện JSP và tên database được giữ như trước. Các lớp cũ `Accounts`, `Orders`, `Catalog`, `Management`, `Backups`, `Media` đã được đổi tên có hậu tố `Service`; khi đọc hướng dẫn cũ hãy dùng tên mới trong bảng trên.

## Kiểm tra bản refactor ngày 19/11/2026

- Build WAR thành công bằng Maven và JDK 21.
- 9 bài kiểm thử đều qua: 1 bài kiểm tra mật khẩu và 8 bài kiểm tra nghiệp vụ trên database `ClassicTest` riêng. Có kiểm tra rollback, mua đồng thời, đổi trả, kho, hồ sơ, cơ sở, liên hệ, khôi phục mật khẩu và backup/restore.
- 71 lượt kiểm tra HTTP đều qua trên Tomcat 10.1: đăng nhập và các màn hình của 4 nhóm tài khoản, chặn sai quyền, CSRF và đăng xuất.
- Kiểm tra mã nguồn xác nhận servlet không import DAO trực tiếp; SQL nghiệp vụ nằm trong package `dao`.
