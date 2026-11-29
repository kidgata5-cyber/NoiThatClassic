<%-- Chức năng: Giao diện đăng nhập cho bốn nhóm tài khoản. --%>
<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<div class="auth-layout">
  <div class="auth-image"><img src="${base}/assets/images/home.jpg" alt="" width="800" height="1000"><p>Về nhà.<br>Về với điều<br>mình yêu.<small>Một không gian dành riêng cho bạn,<br>bắt đầu từ những lựa chọn nhỏ.</small></p></div>
  <section class="auth-panel">
    <p class="eyebrow">CHÀO MỪNG TRỞ LẠI</p><h1>Đăng nhập.</h1><p class="muted">Tiếp tục trải nghiệm tại Classic Living.</p>
    <nav class="role-tabs" aria-label="Nhóm đăng nhập">
      <a href="${base}/login?role=customer" ${empty param.role or param.role eq 'customer' ? 'aria-current="page"' : ''}>Khách hàng</a>
      <a href="${base}/login?role=staff" ${param.role eq 'staff' ? 'aria-current="page"' : ''}>Nhân viên</a>
      <a href="${base}/login?role=manager" ${param.role eq 'manager' ? 'aria-current="page"' : ''}>Quản lý</a>
      <a href="${base}/login?role=admin" ${param.role eq 'admin' ? 'aria-current="page"' : ''}>Admin</a>
    </nav>
    <form method="post" class="stack">
      <input type="hidden" name="csrf" value="${sessionScope.csrf}">
      <input type="hidden" name="role" value='<c:out value="${empty param.role ? 'customer' : param.role}"/>'>
      <label>Tên đăng nhập<input name="username" maxlength="100" placeholder="Nhập tên tài khoản của bạn" autocomplete="username" required></label>
      <label>Mật khẩu<span class="password-field"><input id="login-password" name="password" type="password" maxlength="128" placeholder="Nhập mật khẩu" autocomplete="current-password" required><button class="password-toggle" type="button" data-toggle-password aria-controls="login-password" aria-label="Hiện mật khẩu" aria-pressed="false"><svg class="icon" aria-hidden="true"><use href="${base}/assets/icons.svg#eye"/></svg></button></span></label>
      <a class="forgot-link" href="${base}/forgot">Quên mật khẩu?</a>
      <button>Đăng nhập <svg class="icon" aria-hidden="true"><use href="${base}/assets/icons.svg#arrow"/></svg></button>
    </form>
    <p class="muted">Chưa có tài khoản? <a class="text-link" href="${base}/register">Đăng ký ngay</a></p>
  </section>
</div>
<%@ include file="footer.jspf" %>
