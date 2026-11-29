<%-- Chức năng: Tìm, lọc, sắp xếp và xem danh sách sản phẩm. --%>
<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<section class="catalog-intro"><div><p class="eyebrow">BỘ SƯU TẬP CLASSIC LIVING</p><h1>Một món đồ mới.<br><span>Một cảm giác khác.</span></h1></div><p>Từ góc nhỏ yêu thích đến cả căn phòng.<br>Tìm điều vừa vặn với không gian của bạn.</p></section>
<nav class="category-pills" aria-label="Chọn danh mục"><a href="${base}/products" ${empty param.category or param.category eq '0' ? 'aria-current="page"' : ''}>Tất cả sản phẩm</a><c:forEach items="${categories}" var="d"><a href="${base}/products?category=${d.maDanhMuc}" ${param.category eq d.maDanhMuc ? 'aria-current="page"' : ''}><c:out value="${d.tenDanhMuc}"/><small>${d.soSanPham}</small></a></c:forEach></nav>
<div class="catalog-layout">
  <details class="catalog-filter-panel" open>
    <summary><span><svg class="icon" aria-hidden="true"><use href="${base}/assets/icons.svg#filter"/></svg> Bộ lọc tìm kiếm</span><svg class="icon filter-chevron" aria-hidden="true"><use href="${base}/assets/icons.svg#down"/></svg></summary>
    <form class="catalog-filter" method="get" role="search">
      <label>Từ khóa<input name="q" maxlength="100" placeholder="Bạn đang tìm món đồ gì?" value='<c:out value="${param.q}"/>'></label>
      <label>Danh mục<select name="category"><option value="0">Tất cả danh mục</option><c:forEach items="${categories}" var="d"><option value="${d.maDanhMuc}" ${param.category eq d.maDanhMuc ? 'selected' : ''}><c:out value="${d.tenDanhMuc}"/></option></c:forEach></select></label>
      <fieldset class="price-range"><legend>Khoảng giá (₫)</legend><label><span class="sr-only">Giá từ</span><input type="number" min="0" step="1000" name="min" value='<c:out value="${param.min}"/>' placeholder="Từ"></label><span aria-hidden="true">–</span><label><span class="sr-only">Giá đến</span><input type="number" min="0" step="1000" name="max" value='<c:out value="${param.max}"/>' placeholder="Đến"></label></fieldset>
      <label>Sắp xếp theo<select name="sort"><option value="new">Mới nhất</option><option value="price-asc" ${param.sort eq 'price-asc' ? 'selected' : ''}>Giá tăng dần</option><option value="price-desc" ${param.sort eq 'price-desc' ? 'selected' : ''}>Giá giảm dần</option><option value="name" ${param.sort eq 'name' ? 'selected' : ''}>Tên A–Z</option></select></label>
      <button>Áp dụng bộ lọc <svg class="icon" aria-hidden="true"><use href="${base}/assets/icons.svg#arrow"/></svg></button><a class="reset-filter" href="${base}/products">Xóa bộ lọc</a>
    </form>
    <div class="filter-note"><svg class="icon" aria-hidden="true"><use href="${base}/assets/icons.svg#chat"/></svg><p>Cần thêm một gợi ý?<br><a href="${base}/contact">Trao đổi với cửa hàng ↗</a></p></div>
  </details>
  <section class="catalog-results" aria-label="Kết quả sản phẩm">
    <div class="catalog-toolbar"><p><strong>${products.size()}</strong> sản phẩm<c:if test="${not empty param.q}"> cho “<c:out value="${param.q}"/>”</c:if></p><span>THÊM CẢM HỨNG CHO MỖI NGÀY</span></div>
    <c:if test="${empty products}"><div class="empty-state"><svg class="icon" aria-hidden="true"><use href="${base}/assets/icons.svg#search"/></svg><h2>Chưa tìm thấy món đồ phù hợp</h2><p>Thử một từ khóa khác hoặc mở rộng khoảng giá nhé.</p><a class="button" href="${base}/products">Xem tất cả sản phẩm</a></div></c:if>
    <div class="product-grid"><c:forEach items="${products}" var="p"><%@ include file="product-card.jspf" %></c:forEach></div>
  </section>
</div>
<%@ include file="footer.jspf" %>
