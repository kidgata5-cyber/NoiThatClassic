/**
 * Các lớp truy cập dữ liệu: chứa SQL, tham số JDBC và kết quả truy vấn.
 * DAO nhận Connection từ service phải dùng đúng kết nối đó để các bước cùng được commit hoặc rollback.
 * DAO không nhận HttpServletRequest, không chuyển trang và không xử lý mật khẩu dạng thô.
 * Db hỗ trợ mở/đóng kết nối và PreparedStatement; service quyết định trình tự nghiệp vụ và giao dịch.
 */
package vn.classic.dao;
