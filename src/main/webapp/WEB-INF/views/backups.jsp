<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<div class="page-heading"><h1>Sao lưu &amp; khôi phục</h1></div>
<c:if test="${not empty backupError}"><div class="notice"><c:out value="${backupError}"/></div></c:if>
<section class="panel"><h2>Tạo bản sao lưu</h2><p>Bản .bak được SQL Server ghi vào thư mục sao lưu mặc định trên máy chủ.</p><form method="post" class="section-space"><input type="hidden" name="csrf" value="${sessionScope.csrf}"><button>Sao lưu database</button></form></section>
<section class="panel section-space"><h2>Khôi phục bản đã lưu</h2><p>Thao tác thay dữ liệu hiện tại bằng bản được chọn và đăng xuất các tài khoản. Hệ thống tạo thêm một bản sao lưu trước khi khôi phục.</p>
<form method="post" action="${base}/admin/restore" class="stack wide-form"><input type="hidden" name="csrf" value="${sessionScope.csrf}"><label>Bản sao lưu<select name="file" required><option value="">Chọn bản sao lưu</option><c:forEach items="${backups}" var="b"><option value='<c:out value="${b.name}"/>'><c:out value="${b.name}"/> · ${b.size} KB</option></c:forEach></select></label><label>Mật khẩu admin<input name="password" type="password" autocomplete="current-password" required></label><label>Nhập KHOI PHUC để xác nhận<input name="confirm" pattern="KHOI PHUC" required></label><button class="danger" data-confirm="Khôi phục database về thời điểm của bản đã chọn?">Khôi phục dữ liệu</button></form></section>
<%@ include file="footer.jspf" %>
