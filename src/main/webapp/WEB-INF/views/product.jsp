<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<a class="back-link" href="${base}/products">← Trở về sản phẩm</a>
<section class="detail-layout">
  <div class="detail-image"><c:choose><c:when test="${not empty product.hinhAnh}"><img src="${base}/${product.hinhAnh.startsWith('upload-') ? 'media' : 'assets/images'}/<c:out value='${product.hinhAnh}'/>" alt='<c:out value="${product.tenSanPham}"/>' width="800" height="800"></c:when><c:otherwise><span class="no-image">Đang cập nhật ảnh</span></c:otherwise></c:choose></div>
  <div class="detail-copy"><p class="eyebrow"><c:out value="${product.tenDanhMuc}"/></p><h1><c:out value="${product.tenSanPham}"/></h1><p class="detail-price"><fmt:formatNumber value="${product.giaBan}"/> ₫</p><p><c:out value="${product.moTa}"/></p><p class="stock-label">${product.soLuongTon gt 0 ? 'Còn hàng' : 'Tạm hết hàng'} · ${product.soLuongTon} sản phẩm</p>
  <c:choose><c:when test="${user.role eq 'customer' and product.soLuongTon gt 0}"><form action="${base}/account/cart" method="post"><input type="hidden" name="csrf" value="${sessionScope.csrf}"><input type="hidden" name="action" value="add"><input type="hidden" name="product" value="${product.maSanPham}"><label>Số lượng<input name="quantity" type="number" value="1" min="1" max="${product.soLuongTon lt 999 ? product.soLuongTon : 999}" required></label><button>Thêm vào giỏ hàng ↗</button></form></c:when><c:when test="${empty user}"><a class="button" href="${base}/login">Đăng nhập để mua hàng</a></c:when></c:choose>
  <a class="text-link" href="${base}/contact">Cần tư vấn về sản phẩm?</a></div>
</section>
<section class="review-section"><h2>Khách hàng chia sẻ</h2><c:if test="${empty reviews}"><p class="muted">Sản phẩm chưa có đánh giá.</p></c:if><c:forEach items="${reviews}" var="r"><article class="review"><strong><c:out value="${r.hoTenKH}"/></strong><span class="rating">${r.soSao}/5 ★</span><p><c:out value="${r.noiDung}"/></p><small class="muted"><fmt:formatDate value="${r.ngayDanhGia}" pattern="dd/MM/yyyy"/></small></article></c:forEach></section>
<%@ include file="footer.jspf" %>
