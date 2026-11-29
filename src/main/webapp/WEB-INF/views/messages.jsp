<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<div class="page-heading"><h1>Liên hệ khách hàng</h1></div><c:if test="${empty messages}"><div class="empty-state">Chưa có tin nhắn.</div></c:if>
<c:forEach items="${messages}" var="m"><details class="panel"><summary><c:out value="${m.hoTen}"/> · <c:out value="${m.email}"/> · ${empty m.traLoi ? 'Chưa xử lý' : 'Đã xử lý'}</summary><p class="message-body"><c:out value="${m.noiDung}"/></p><form class="stack" method="post"><input type="hidden" name="csrf" value="${sessionScope.csrf}"><input type="hidden" name="id" value="${m.maLienHe}"><label>Nội dung trả lời ghi nhận<textarea name="reply" maxlength="2000" required><c:out value="${m.traLoi}"/></textarea></label><p class="muted small-text">Nội dung được lưu để theo dõi. Nhân viên liên hệ khách qua email hiển thị ở trên.</p><button>Lưu trả lời</button></form></details></c:forEach>
<%@ include file="footer.jspf" %>
