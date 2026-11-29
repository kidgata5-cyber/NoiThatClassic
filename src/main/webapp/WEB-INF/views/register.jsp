<%-- Chức năng: Đăng ký. --%>
<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<div class="auth-layout"><div class="auth-image"><img src="${base}/assets/images/home.jpg" alt="" width="800" height="900"><p>Mỗi góc nhà,<br>một chút bạn.<small>Chọn những điều khiến bạn<br>muốn trở về nhà mỗi ngày.</small></p></div><section class="auth-panel">

  <h1>Tạo tài khoản</h1><form method="post" class="stack"><input type="hidden" name="csrf" value="${sessionScope.csrf}"><label>Họ và tên<input name="name" maxlength="100" autocomplete="name" required></label><label>Email<input name="email" type="email" maxlength="150" autocomplete="email" required></label><label>Số điện thoại<input name="phone" type="tel" pattern="[0-9+]{9,15}" maxlength="15" autocomplete="tel" required></label><label>Tên đăng nhập<input name="username" pattern="[A-Za-z0-9_.-]{3,100}" maxlength="100" autocomplete="username" required></label><label>Mật khẩu<input name="password" type="password" minlength="6" maxlength="128" autocomplete="new-password" required></label><label>Nhập lại mật khẩu<input name="confirm" type="password" minlength="6" maxlength="128" autocomplete="new-password" required></label><button>Đăng ký</button></form><a href="${base}/login">Đã có tài khoản? Đăng nhập</a>

</section></div>
<%@ include file="footer.jspf" %>
