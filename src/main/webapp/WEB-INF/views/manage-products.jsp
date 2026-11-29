<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<div class="page-heading"><h1>Quản lý sản phẩm</h1><a class="button" href="${base}/manager/product">Thêm sản phẩm +</a></div>
<div class="table-wrap"><table><thead><tr><th>Mã</th><th>Sản phẩm</th><th>Danh mục</th><th>Giá bán</th><th>Tồn kho</th><th>Trạng thái</th><th></th></tr></thead><tbody><c:forEach items="${products}" var="p"><tr><td>#${p.maSanPham}</td><td><c:out value="${p.tenSanPham}"/></td><td><c:out value="${p.tenDanhMuc}"/></td><td><fmt:formatNumber value="${p.giaBan}"/> ₫</td><td>${p.soLuongTon}</td><td>${p.dangBan ? 'Đang bán' : 'Ngừng bán'}</td><td><a href="${base}/manager/product?id=${p.maSanPham}">Chỉnh sửa ↗</a></td></tr></c:forEach></tbody></table></div>
<%@ include file="footer.jspf" %>
