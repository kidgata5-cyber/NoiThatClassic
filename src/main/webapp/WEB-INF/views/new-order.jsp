<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<div class="page-heading"><h1>Tạo đơn tại quầy</h1></div>
<form class="panel stack wide-form" method="post"><input type="hidden" name="csrf" value="${sessionScope.csrf}"><input type="hidden" name="checkoutKey" value="${checkoutKey}"><label>Khách hàng<select name="customer" required><option value="">Chọn khách hàng</option><c:forEach items="${customers}" var="k"><option value="${k.maKhachHang}"><c:out value="${k.hoTenKH}"/> · <c:out value="${k.sdtKH}"/></option></c:forEach></select></label>
<div data-order-items><div class="counter-item"><label>Sản phẩm<select name="product" required><option value="">Chọn sản phẩm</option><c:forEach items="${products}" var="p"><option value="${p.maSanPham}" ${p.soLuongTon eq 0 ? 'disabled' : ''}><c:out value="${p.tenSanPham}"/> · <fmt:formatNumber value="${p.giaBan}"/> ₫ · Tồn ${p.soLuongTon}</option></c:forEach></select></label><label>Số lượng<input type="number" name="quantity" min="1" max="999" value="1" required></label><button type="button" class="danger" data-remove-item>Bỏ dòng</button></div></div>
<button type="button" class="outline" data-add-item>Thêm sản phẩm +</button>
<label>Người nhận<input name="recipient" maxlength="100" required></label><label>Số điện thoại<input name="phone" type="tel" pattern="[0-9+]{9,15}" maxlength="15" required></label><label>Địa chỉ giao hàng<input name="address" maxlength="255" required></label><p class="muted">Thanh toán COD. Hàng được trừ khỏi kho khi tạo đơn.</p><button>Tạo đơn hàng</button></form>
<%@ include file="footer.jspf" %>
