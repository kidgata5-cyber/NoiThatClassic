# Classic Living — JAV102

Website bán nội thất dùng Java 21, Maven WAR, Jakarta Servlet 6.0, JSP/JSTL và JDBC SQL Server. Project chạy trên Tomcat 10.1 và có thể import trực tiếp vào Eclipse bằng Existing Maven Projects.

## Chạy nhanh

Project được lưu tại `D:\JAV102 - Dự án Java 1\NoiThatClassic`.

Website dùng database `NoiThatClassic` tại `localhost:1433`. Cấu hình mặc định nằm trong `src/main/resources/application.properties`, tài khoản SQL Server `sa`, mật khẩu `12345`. Có thể ghi đè bằng file `config/local.properties` theo mẫu có sẵn, hoặc các biến môi trường `DB_URL`, `DB_USER`, `DB_PASSWORD`.

Trong PowerShell tại thư mục project, chạy

```powershell
powershell -ExecutionPolicy Bypass -File .\run.ps1
```

Script tự build Maven, tạo bản Tomcat riêng trong `runtime`, chạy ẩn và in URL `http://localhost:8080/NoiThatClassic/`. Maven được tải từ Maven Central khi máy chưa có Maven và được kiểm tra SHA-512. Lần đầu cần Internet để lấy Maven và các thư viện.

Nếu cổng 8080 đang có ứng dụng khác, chạy

```powershell
powershell -ExecutionPolicy Bypass -File .\run.ps1 -Port 8085
```

Dừng bản Tomcat do script mở bằng

```powershell
powershell -ExecutionPolicy Bypass -File .\stop.ps1
```

Sau khi sửa Java, dừng rồi chạy lại để build và nạp bản mới. Nhật ký nằm trong `runtime/logs`. Thư mục `runtime` được tạo khi chạy.

## Chạy bằng Eclipse

1. Dừng bản chạy bằng `stop.ps1` để giải phóng cổng 8080.
2. Chọn **File → Import → Maven → Existing Maven Projects**.
3. Chọn root `D:\JAV102 - Dự án Java 1\NoiThatClassic`, đánh dấu `pom.xml`, bấm **Finish**.
4. Trong **Window → Preferences → Java → Installed JREs**, chọn JDK 21. Project dùng execution environment **JavaSE-21**.
5. Nhấp phải project → **Maven → Update Project**. Đợi tải thư viện và build xong.
6. Trong **Servers**, thêm **Apache Tomcat v10.1** với thư mục `D:\apache-tomcat-10.1.54`, chọn JDK 21.
7. Chọn **Add and Remove…**, thêm project `NoiThatClassic`, rồi **Start**.
8. Mở `http://localhost:8080/NoiThatClassic/`.

Khi dùng file cấu hình riêng trong Eclipse, thêm `-Dclassic.config="D:/JAV102 - Dự án Java 1/NoiThatClassic/config/local.properties"` vào **Open launch configuration → Arguments → VM arguments** của server. Cũng có thể sửa trực tiếp `application.properties` rồi build/publish lại.

## Tài khoản hiện có

| Nhóm       | Tên đăng nhập | Mật khẩu |
| ---------- | ------------- | -------- |
| Khách hàng | khachhang     | 123456   |
| Nhân viên  | nhanvien      | 123456   |
| Quản lý    | quanly        | 123456   |
| Admin      | admin         | 123456   |

Chọn đúng nhóm tại trang đăng nhập. Server xác thực và kiểm tra quyền với từng yêu cầu. Khách có thể tự đăng ký. Quản lý tạo tài khoản nhân viên. Admin tạo tài khoản nội bộ và chuyển quyền giữa nhân viên, quản lý. Mật khẩu được lưu bằng PBKDF2 với salt ngẫu nhiên. Định dạng mật khẩu trước đây vẫn đăng nhập được và được nâng cấp khi đăng nhập.

## Database

Trên máy này database đã có sẵn. Ứng dụng tự chạy migration bổ sung khi khởi động.

Trên một SQL Server mới, chạy `database/01-tao-database.sql` rồi `database/02-san-pham.sql` bằng SSMS trước khi mở website. File đầu chỉ dành cho database trống. Nó dừng nếu đã có bảng. Khi khởi động lần đầu với bộ SQL này, ứng dụng khởi tạo mật khẩu `123456` cho bốn tài khoản mẫu có placeholder `!CHUA_CAU_HINH_MAT_KHAU!`. Các tài khoản đã có mật khẩu hợp lệ tiếp tục dùng mật khẩu hiện tại.

Migration nằm ở `src/main/resources/migration.sql` và `vn.classic.db.Migrations`. Ứng dụng bổ sung bảy bảng để thực hiện các nghiệp vụ có trong use case

| Bảng            | Mục đích                                                   |
| --------------- | ---------------------------------------------------------- |
| CoSo            | Thông tin cơ sở và trạng thái hoạt động                    |
| HoSoNhanVien    | Chức vụ, ngày vào làm và cơ sở của tài khoản nội bộ        |
| NhatKy          | Theo dõi hoạt động                                         |
| CauHinh         | Thông tin liên hệ và giờ mở cửa                            |
| LienHe          | Tin nhắn khách và nội dung nhân viên đã xử lý              |
| KhoiPhucMatKhau | Yêu cầu xác minh và mã một lần                             |
| BienDongKho     | Nhật ký nhập, xuất, kiểm kê, bán hàng, hủy đơn và trả hàng |

Các cột bổ sung lưu ảnh sản phẩm, trạng thái kinh doanh, giá vốn, hồ sơ tài khoản, phiên bản đăng nhập và khóa chống đặt đơn trùng. Các dòng đơn hàng mới lưu giá bán và giá vốn tại thời điểm đặt.

## Chức năng theo use case

| Đối tượng      | Chức năng và màn hình                                                                                                                                                                                                                             |
| -------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Khách vãng lai | Xem, lọc theo danh mục/khoảng giá, sắp xếp và tìm sản phẩm, xem chi tiết và đánh giá, xem liên hệ/cơ sở, gửi lời nhắn, đăng ký                                                                                                                    |
| Khách hàng     | Đăng nhập, sửa hồ sơ/đổi mật khẩu, quản lý địa chỉ mặc định, thêm/sửa/xóa giỏ hàng, đặt COD, theo dõi và hủy đơn chờ xác nhận, lịch sử mua hàng, đánh giá sản phẩm đã nhận, gửi và theo dõi yêu cầu đổi trả                                       |
| Nhân viên      | Xem/tìm đơn theo mã và người nhận, tạo đơn nhiều sản phẩm cho khách hàng có hồ sơ, xác nhận/giao/thu tiền COD, hủy đơn trước khi giao, xem lịch sử đơn, in phiếu bán hàng, tra tồn kho, ghi nội dung xử lý liên hệ                                |
| Quản lý        | Thêm/sửa/ngừng bán sản phẩm và tải ảnh, thêm/sửa/xóa danh mục rỗng, nhập/xuất/kiểm kê, xem biến động kho, tạo/sửa khách hàng, tạo/sửa/khóa nhân viên và gán cơ sở, nhận hàng trả/duyệt hoàn tiền hoặc từ chối, báo cáo doanh thu và lợi nhuận gộp |
| Admin          | Tài khoản/phân quyền/hồ sơ, quản lý cơ sở, danh mục dùng chung, doanh thu tổng quan, nhật ký hoạt động, yêu cầu khôi phục mật khẩu, liên hệ, cấu hình cửa hàng, sao lưu và khôi phục SQL Server                                                   |

Quên mật khẩu dùng luồng xác minh qua admin. Người dùng gửi tên đăng nhập và thông tin liên hệ. Admin xác minh ngoài hệ thống, cấp mã dùng một lần có hạn 30 phút rồi chuyển mã cho chủ tài khoản. Người dùng nhập mã tại `/reset`. Email tự động chưa được cấu hình. Nội dung trả lời liên hệ được lưu để nhân viên theo dõi và liên hệ trực tiếp với khách.

Phiếu bán hàng có giao diện in bằng trình duyệt. Thanh toán dùng COD. Doanh thu chỉ tính đơn đã giao và thu tiền, trừ giá trị hàng trả đã duyệt. Lợi nhuận gộp dùng giá vốn được lưu tại lúc đặt. Đơn cũ thiếu giá vốn được hiển thị rõ trong báo cáo.

Kho được trừ khi tạo đơn. Hủy đơn hoặc duyệt nhận lại hàng hoàn kho một lần. Đặt hàng được xử lý trong transaction và khóa hàng tồn theo thứ tự mã sản phẩm. Khi kiểm kê, tồn kho gửi từ màn hình được so sánh với giá trị hiện tại. Cùng một khóa đặt hàng gửi lại sẽ trả về đơn đã tạo.

Sao lưu ghi `.bak` vào thư mục backup mặc định của SQL Server. Tài khoản kết nối cần quyền backup/restore và đọc lịch sử backup trong `msdb`. Chức năng khôi phục chỉ nhận bản sao lưu do ứng dụng tạo cho chính database đang cấu hình, kiểm tra bằng `RESTORE VERIFYONLY`, yêu cầu mật khẩu admin và chuỗi xác nhận, đồng thời tạo một bản sao lưu dự phòng trước khi thay dữ liệu. Các yêu cầu ứng dụng khác bị chặn trong lúc restore. Sau restore, mọi phiên đăng nhập phải xác thực lại.

Ảnh người dùng tải lên nằm trong `classic-uploads` dưới `catalina.base`, ngoài WAR. Khi chuyển máy cần sao chép cả thư mục này cùng database.

## Build và kiểm thử

```powershell
.\mvnw.cmd clean verify
```

WAR tạo tại `target/NoiThatClassic.war`. Nếu đã cài Maven, có thể chạy `mvn clean verify` bằng JDK 21.

`PasswordTest` chạy trong build thông thường. `WorkflowTest` chạy khi truyền `-Dclassic.integration=true` cùng `-Ddb.url=...` trỏ tới một bản sao có tên dạng `ClassicTest_YYYYMMDDHHMMSS`. Bộ test kiểm tra và từ chối chạy nghiệp vụ trên database chính. Nó kiểm tra rollback đơn nhiều dòng, gửi lại checkout, hủy/đổi trả lặp, mua đồng thời không vượt tồn, kiểm kê cũ, thay quyền, khôi phục mật khẩu một lần, tạo đơn tại quầy nhiều sản phẩm và backup/restore thực tế.

Bản bàn giao đã được build, kiểm tra các màn hình theo bốn quyền và thử quy trình HTTP trên database riêng gồm đăng ký → cập nhật hồ sơ/địa chỉ → upload ảnh sản phẩm → nhập kho → giỏ hàng → đặt COD → giao/thu tiền → in phiếu → đánh giá → đổi trả. Đã kiểm tra chặn CSRF và truy cập sai quyền.

## Ảnh và font

Ảnh là ảnh minh họa để trình bày dữ liệu của đồ án. Tên và giá sản phẩm được lấy từ database của bạn. Khi dùng hàng hóa thực tế, thay bằng ảnh của cửa hàng qua màn hình quản lý sản phẩm.

Ảnh phòng khách từ [Unsplash](https://unsplash.com), lưu cục bộ ở `assets/images/home.jpg`. Nguồn tải là `https://images.unsplash.com/photo-1600210492486-724fe5c67fb0`.

Ảnh sản phẩm từ [IKEA Cyprus](https://www.ikea.com.cy/en/products/) và CDN ảnh của IKEA, lưu theo `product-1.jpg` đến `product-22.jpg`. Mã ảnh nguồn lần lượt là 40563776, 00529478, 70294339, 50586555, 00541418, 10361746, 80449901, 90464279, 29516994, 49443039, 59385977, 30498418, 10534318, 89502055, 89002425, 19278328, 50522040, 49443044, 49572427, 80458815, 50334751, 20498904. Ảnh được tải từ mẫu URL `https://ikeacyprus.akamaized.net/images/1860x1860/2/variantimages/{ma}/0.jpg`.

Font [Inter](https://rsms.me/inter/) gồm subset tiếng Việt và Latin được lưu cục bộ trong `assets/fonts`, kèm giấy phép OFL. Website hoạt động với bộ ảnh và font cục bộ.

## Tìm file theo chức năng

Xem [TIM-CODE-THEO-CHUC-NANG.md](TIM-CODE-THEO-CHUC-NANG.md). Mỗi chức năng có servlet riêng và ghi chú tiếng Việt ở đầu file. Ví dụ: `LoginServlet.java` xử lý đăng nhập, `CartServlet.java` xử lý giỏ hàng, `InventoryServlet.java` xử lý kho. Các form tài khoản được tách thành `login.jsp`, `register.jsp`, `forgot-password.jsp`, `reset-password.jsp`.

## Servlet - Service - DAO

Xem [CAU-TRUC-DAO.md](CAU-TRUC-DAO.md) để tra các lớp DAO, service và luồng đăng nhập. SQL nghiệp vụ đã được tách khỏi servlet và service sang package `vn.classic.dao`.
Thu pull request
