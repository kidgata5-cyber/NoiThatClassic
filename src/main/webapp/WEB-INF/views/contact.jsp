<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<div class="page-heading"><h1>Cùng chọn món đồ phù hợp.</h1></div>
<div class="two-columns"><section class="panel"><h2>Gửi lời nhắn</h2><form method="post" class="stack"><input type="hidden" name="csrf" value="${sessionScope.csrf}"><label>Họ tên<input name="name" maxlength="100" required></label><label>Email để cửa hàng liên hệ<input name="email" type="email" maxlength="150" required></label><label>Nội dung<textarea name="message" rows="5" maxlength="2000" required></textarea></label><button>Gửi tin nhắn ↗</button></form></section>
<section class="contact-info"><h2><c:out value="${settings['store.name']}"/></h2><c:if test="${not empty settings['store.address']}"><p><c:out value="${settings['store.address']}"/></p></c:if><c:if test="${not empty settings['store.phone']}"><p>Điện thoại · <c:out value="${settings['store.phone']}"/></p></c:if><c:if test="${not empty settings['store.email']}"><p>Email · <c:out value="${settings['store.email']}"/></p></c:if><p><c:out value="${settings['store.hours']}"/></p>
<c:forEach items="${branches}" var="b"><article class="branch"><h3><c:out value="${b.tenCoSo}"/></h3><p><c:out value="${b.diaChi}"/></p><p><c:out value="${b.sdt}"/></p></article></c:forEach></section></div>
<%@ include file="footer.jspf" %>
