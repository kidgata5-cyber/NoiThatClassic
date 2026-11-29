<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<div class="page-heading"><h1>Nhật ký hoạt động</h1><span class="muted">300 thao tác gần nhất</span></div>
<div class="table-wrap"><table><thead><tr><th>Thời gian</th><th>Tài khoản</th><th>Hành động</th><th>Chi tiết</th></tr></thead><tbody><c:forEach items="${logs}" var="l"><tr><td><fmt:formatDate value="${l.thoiGian}" pattern="dd/MM/yyyy HH:mm:ss"/></td><td><c:out value="${l.tenDangNhap}"/></td><td><c:out value="${l.hanhDong}"/></td><td><c:out value="${l.chiTiet}"/></td></tr></c:forEach></tbody></table></div>
<%@ include file="footer.jspf" %>
