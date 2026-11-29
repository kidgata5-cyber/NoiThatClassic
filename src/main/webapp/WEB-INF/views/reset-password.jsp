<%-- Chức năng: Đặt lại mật khẩu. --%>
<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<div class="auth-layout"><div class="auth-image"><img src="${base}/assets/images/home.jpg" alt="" width="800" height="900"><p>Mỗi góc nhà,<br>một chút bạn.<small>Chọn những điều khiến bạn<br>muốn trở về nhà mỗi ngày.</small></p></div><section class="auth-panel">

  <h1>Đặt lại mật khẩu</h1><form method="post" class="stack"><input type="hidden" name="csrf" value="${sessionScope.csrf}"><label>Tên đăng nhập<input name="username" maxlength="100" required></label><label>Mã khôi phục<input name="code" maxlength="100" required></label><label>Mật khẩu mới<input name="password" type="password" minlength="6" maxlength="128" autocomplete="new-password" required></label><label>Nhập lại mật khẩu<input name="confirm" type="password" minlength="6" maxlength="128" autocomplete="new-password" required></label><button>Lưu mật khẩu mới</button></form><a href="${base}/login">Quay lại đăng nhập</a>

</section></div>
<%@ include file="footer.jspf" %>
