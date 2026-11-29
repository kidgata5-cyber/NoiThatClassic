# Tìm code theo chức năng

Các servlet nằm trong `src/main/java/vn/classic/web`. Mỗi file có ghi chú chức năng bằng tiếng Việt ở đầu.

`show()` hiển thị màn hình khi truy cập GET. `submit()` xử lý biểu mẫu POST. `BaseServlet` gọi hai hàm này và xử lý thông báo, lỗi, chuyển trang dùng chung.

| Chức năng | File xử lý | Đường dẫn |
| --- | --- | --- |
| Trang chủ và sản phẩm nổi bật | `HomeServlet.java` | `/`, `/home` |
| Danh sách, tìm kiếm và lọc sản phẩm | `ProductListServlet.java` | `/products` |
| Chi tiết sản phẩm và đánh giá | `ProductDetailServlet.java` | `/product` |
| Đăng nhập theo bốn nhóm tài khoản | `LoginServlet.java` | `/login` |
| Đăng ký tài khoản khách hàng | `RegisterServlet.java` | `/register` |
| Gửi yêu cầu quên mật khẩu | `ForgotPasswordServlet.java` | `/forgot` |
| Đặt lại mật khẩu bằng mã khôi phục | `ResetPasswordServlet.java` | `/reset` |
| Đăng xuất và hủy phiên đăng nhập | `LogoutServlet.java` | `/logout` |
| Thông tin liên hệ và gửi lời nhắn | `ContactServlet.java` | `/contact` |
| Hồ sơ cá nhân và đổi mật khẩu | `ProfileServlet.java` | `/profile`, `/account/profile` |
| Thêm, sửa, xóa và chọn địa chỉ mặc định | `AddressServlet.java` | `/account/address` |
| Danh sách đơn hàng của khách hàng | `CustomerOrdersServlet.java` | `/account`, `/account/orders` |
| Giỏ hàng và đặt hàng COD | `CartServlet.java` | `/account/cart` |
| Chi tiết, trạng thái đơn hàng và in phiếu bán hàng | `OrderDetailServlet.java` | `/account/order`, `/staff/order`, `/staff/invoice` |
| Lịch sử mua hàng, đánh giá và yêu cầu đổi trả | `PurchaseHistoryServlet.java` | `/account/history` |
| Nhân viên tìm kiếm và theo dõi đơn hàng | `StaffOrdersServlet.java` | `/staff`, `/staff/orders` |
| Nhân viên tạo đơn hàng tại quầy | `CreateOrderServlet.java` | `/staff/new-order` |
| Nhân viên tra cứu tồn kho | `StockLookupServlet.java` | `/staff/stock` |
| Báo cáo doanh thu, lợi nhuận và tổng quan | `RevenueServlet.java` | `/manager`, `/admin`, `/manager/revenue`, `/admin/revenue` |
| Quản lý sản phẩm và tải ảnh sản phẩm | `ProductManagementServlet.java` | `/manager/products`, `/manager/product` |
| Thêm, sửa và xóa danh mục sản phẩm | `CategoryManagementServlet.java` | `/manager/categories`, `/admin/categories` |
| Nhập kho, xuất kho, kiểm kê và biến động kho | `InventoryServlet.java` | `/manager/inventory` |
| Quản lý hồ sơ và tạo tài khoản khách hàng | `CustomerManagementServlet.java` | `/manager/customers` |
| Quản lý nhân viên, tài khoản và phân quyền | `AccountManagementServlet.java` | `/manager/staff`, `/admin/accounts` |
| Duyệt hoặc từ chối yêu cầu đổi trả | `ReturnManagementServlet.java` | `/manager/returns` |
| Xem và ghi nội dung trả lời liên hệ | `MessageManagementServlet.java` | `/staff/messages`, `/admin/messages` |
| Quản lý cơ sở cửa hàng | `BranchManagementServlet.java` | `/admin/branches` |
| Xem nhật ký hoạt động hệ thống | `AuditLogServlet.java` | `/admin/logs` |
| Cấu hình thông tin cửa hàng | `StoreSettingsServlet.java` | `/admin/settings` |
| Admin cấp mã khôi phục mật khẩu | `PasswordRecoveryManagementServlet.java` | `/admin/recovery` |
| Sao lưu và khôi phục database | `DatabaseBackupServlet.java` | `/admin/backups`, `/admin/restore` |

## Giao diện đăng nhập và tài khoản

Các file nằm trong `src/main/webapp/WEB-INF/views`:

- `login.jsp`: đăng nhập.
- `register.jsp`: đăng ký.
- `forgot-password.jsp`: gửi yêu cầu quên mật khẩu.
- `reset-password.jsp`: đặt lại mật khẩu bằng mã được cấp.

## Các lớp hỗ trợ

- `service/AccountService.java`: nghiệp vụ tài khoản và truy vấn bảng `TaiKhoan`.
- `security/Password.java`: băm và kiểm tra mật khẩu.
- `db/Db.java`: mở kết nối SQL Server và thực hiện truy vấn.
- `web/SecurityFilter.java`: kiểm tra phiên đăng nhập, quyền truy cập và CSRF.
- `web/StaticResourcesServlet.java`: trả ảnh, font, CSS, JavaScript và xử lý URL không tồn tại.

Ví dụ luồng đăng nhập: `login.jsp` → `LoginServlet.submit()` → `AccountService.login()` → `Db` → SQL Server.

Không còn gom các chức năng vào `StoreServlet.java` và `auth.jsp`.

## DAO

Xem [CAU-TRUC-DAO.md](CAU-TRUC-DAO.md) để tìm các file truy vấn database và tên service mới.
