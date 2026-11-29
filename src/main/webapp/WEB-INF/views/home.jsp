<%-- Chức năng: Trang chủ cửa hàng, danh mục và sản phẩm gợi ý. --%>
<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<section class="hero-room" aria-labelledby="hero-title">
  <img class="hero-room-image" src="${base}/assets/images/home.jpg" alt="Phòng khách ngập nắng với sofa màu da bò, bàn trà gỗ và cây xanh" width="1400" height="1050" fetchpriority="high">
  <div class="hero-room-shade"></div>
  <div class="hero-room-copy">
    <p class="eyebrow light-eyebrow"><span></span> NHỮNG MÓN ĐỒ LÀM NÊN TỔ ẤM</p>
    <h1 id="hero-title">Không gian mới.<br>Cảm hứng <em>mới.</em></h1>
    <p>Nội thất hiện đại, vừa vặn với căn nhà<br class="desktop-break"> và cách bạn tận hưởng mỗi ngày.</p>
    <a class="button cream" href="${base}/products">Khám phá bộ sưu tập <svg class="icon" aria-hidden="true"><use href="${base}/assets/icons.svg#arrow"/></svg></a>
  </div>
  <div class="hero-bottom"><a href="#curated-products">Tìm cảm hứng cho nhà bạn <span aria-hidden="true">↓</span></a><span>CLASSIC LIVING <i></i> MAKE ROOM FOR YOU</span></div>
</section>

<section class="category-section" aria-labelledby="category-title">
  <div class="section-heading"><div><p class="eyebrow">MỖI MÓN ĐỒ, MỘT CÂU CHUYỆN</p><h2 id="category-title">Bạn đang tìm điều gì?</h2></div><a class="text-link" href="${base}/products">Tất cả danh mục <svg class="icon" aria-hidden="true"><use href="${base}/assets/icons.svg#diagonal"/></svg></a></div>
  <nav class="category-gallery" aria-label="Danh mục sản phẩm">
    <c:forEach items="${categories}" var="d">
      <c:set var="categoryItem" value="${categoryProducts[d.maDanhMuc]}"/>
      <a class="category-tile" href="${base}/products?category=${d.maDanhMuc}">
        <span class="category-art"><c:if test="${not empty categoryItem.hinhAnh}"><img src="${base}/${categoryItem.hinhAnh.startsWith('upload-') ? 'media' : 'assets/images'}/<c:out value='${categoryItem.hinhAnh}'/>" alt="" width="240" height="240" loading="lazy"></c:if></span>
        <span class="category-name"><c:out value="${d.tenDanhMuc}"/><svg class="icon" aria-hidden="true"><use href="${base}/assets/icons.svg#diagonal"/></svg></span><small>${d.soSanPham} sản phẩm</small>
      </a>
    </c:forEach>
  </nav>
</section>

<section class="home-products" id="curated-products" aria-labelledby="curated-title">
  <div class="section-heading"><div><p class="eyebrow">MỘT CHÚT THAY ĐỔI, NHIỀU CẢM HỨNG</p><h2 id="curated-title">Những lựa chọn cho tổ ấm.</h2></div><a class="text-link" href="${base}/products">Xem ${productCount} sản phẩm <svg class="icon" aria-hidden="true"><use href="${base}/assets/icons.svg#diagonal"/></svg></a></div>
  <div class="product-grid"><c:forEach items="${products}" var="p"><%@ include file="product-card.jspf" %></c:forEach></div>
</section>

<section class="living-story" aria-labelledby="story-title">
  <div class="story-art"><span class="story-orbit" aria-hidden="true"></span><img src="${base}/assets/images/product-14.jpg" alt="Ghế thư giãn với khung gỗ sáng và đệm xám" width="900" height="900" loading="lazy"><span class="story-label">THE ART OF SLOW LIVING</span></div>
  <div class="story-copy"><p class="eyebrow">KHÔNG CHỈ LÀ NỘI THẤT</p><h2 id="story-title">Ít hơn.<br>Nhưng đúng<br><em>với bạn.</em></h2><p>Một chiếc ghế cho cuốn sách đang đọc dở. Một chiếc bàn cho bữa tối thật lâu. Những món đồ giản dị, để mỗi ngày ở nhà đều đáng mong chờ.</p><a class="text-link" href="${base}/products?category=2">Tìm góc thư giãn của bạn <svg class="icon" aria-hidden="true"><use href="${base}/assets/icons.svg#arrow"/></svg></a></div>
</section>

<section class="shopping-notes" aria-label="Mua sắm tại Classic Living">
  <article><span class="note-icon"><svg class="icon" aria-hidden="true"><use href="${base}/assets/icons.svg#grid"/></svg></span><div><h3>Chọn theo cách của bạn</h3><p>Tìm theo danh mục, mức giá và nhu cầu.</p></div></article>
  <article><span class="note-icon"><svg class="icon" aria-hidden="true"><use href="${base}/assets/icons.svg#bag"/></svg></span><div><h3>Đặt hàng thật dễ dàng</h3><p>Thanh toán khi nhận hàng với COD.</p></div></article>
  <article><span class="note-icon"><svg class="icon" aria-hidden="true"><use href="${base}/assets/icons.svg#chat"/></svg></span><div><h3>Cùng tìm món đồ phù hợp</h3><p><a href="${base}/contact">Gửi lời nhắn cho cửa hàng <span aria-hidden="true">↗</span></a></p></div></article>
</section>
<%@ include file="footer.jspf" %>
