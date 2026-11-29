<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<div class="page-heading"><h1>Cấu hình cửa hàng</h1></div>
<form method="post" class="panel stack wide-form"><input type="hidden" name="csrf" value="${sessionScope.csrf}"><label>Tên cửa hàng<input name="name" maxlength="100" value='<c:out value="${settings['store.name']}"/>' required></label><label>Email liên hệ<input name="email" type="email" maxlength="150" value='<c:out value="${settings['store.email']}"/>'></label><label>Số điện thoại<input name="phone" maxlength="15" value='<c:out value="${settings['store.phone']}"/>'></label><label>Địa chỉ<input name="address" maxlength="255" value='<c:out value="${settings['store.address']}"/>'></label><label>Giờ mở cửa<input name="hours" maxlength="200" value='<c:out value="${settings['store.hours']}"/>'></label><button>Lưu cấu hình</button></form>
<%@ include file="footer.jspf" %>
