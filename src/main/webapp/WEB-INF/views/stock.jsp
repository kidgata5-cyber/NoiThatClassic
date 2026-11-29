<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<div class="page-heading"><h1>Tra cứu tồn kho</h1></div><form method="get" class="filter-bar"><label>Tên sản phẩm<input name="q" maxlength="100" value='<c:out value="${param.q}"/>'></label><button>Tìm</button></form>
<div class="table-wrap"><table><thead><tr><th>Mã</th><th>Sản phẩm</th><th>Giá bán</th><th>Tồn kho</th><th>Trạng thái</th></tr></thead><tbody><c:forEach items="${products}" var="p"><tr><td>#${p.maSanPham}</td><td><c:out value="${p.tenSanPham}"/></td><td><fmt:formatNumber value="${p.giaBan}"/> ₫</td><td><strong>${p.soLuongTon}</strong></td><td>${p.dangBan ? 'Đang bán' : 'Ngừng bán'}</td></tr></c:forEach></tbody></table></div>
<%@ include file="footer.jspf" %>
