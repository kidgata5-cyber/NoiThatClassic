<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<div class="page-heading"><h1>Nhập, xuất &amp; kiểm kê</h1></div>
<form method="post" class="panel inventory-form"><input type="hidden" name="csrf" value="${sessionScope.csrf}">
<label>Sản phẩm<select name="product" data-stock-select required><c:forEach items="${products}" var="p"><option value="${p.maSanPham}" data-stock="${p.soLuongTon}"><c:out value="${p.tenSanPham}"/> · Tồn ${p.soLuongTon}</option></c:forEach></select></label>
<label>Loại phiếu<select name="type" data-stock-type><option value="NHAP">Nhập hàng</option><option value="XUAT">Xuất hàng ngoài đơn bán</option><option value="KIEM_KE">Kiểm kê số thực tế</option></select></label>
<label>Số lượng<input name="quantity" type="number" min="0" max="1000000" required></label><label>Đơn giá nhập (₫)<input name="cost" type="number" min="0" max="999999999999" step="0.01" value="0"></label>
<label>Tồn kho trên màn hình<input name="expected" data-stock-expected type="number" min="0" value="${empty products ? 0 : products[0].soLuongTon}" readonly></label><label>Ghi chú<textarea name="note" maxlength="500" required></textarea></label><p class="muted">Với phiếu kiểm kê, số lượng là số thực tế đếm được. Hệ thống kiểm tra tồn kho hiện tại trước khi lưu.</p><button>Ghi phiếu kho</button></form>
<section class="section-space"><h2>100 biến động gần nhất</h2><div class="table-wrap"><table><thead><tr><th>Thời gian</th><th>Sản phẩm</th><th>Loại</th><th>Thay đổi</th><th>Tồn sau</th><th>Người thao tác</th><th>Ghi chú</th></tr></thead><tbody><c:forEach items="${movements}" var="m"><tr><td><fmt:formatDate value="${m.thoiGian}" pattern="dd/MM HH:mm"/></td><td><c:out value="${m.tenSanPham}"/></td><td><c:out value="${m.loai}"/></td><td>${m.thayDoi}</td><td>${m.tonSau}</td><td><c:out value="${m.tenDangNhap}"/></td><td><c:out value="${m.ghiChu}"/></td></tr></c:forEach></tbody></table></div></section>
<%@ include file="footer.jspf" %>
