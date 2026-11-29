<%-- Chức năng: Quên mật khẩu. --%>
<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<div class="auth-layout"><div class="auth-image"><img src="${base}/assets/images/home.jpg" alt="" width="800" height="900"><p>Mỗi góc nhà,<br>một chút bạn.<small>Chọn những điều khiến bạn<br>muốn trở về nhà mỗi ngày.</small></p></div><section class="auth-panel">

  <h1>Quên mật khẩu</h1><p>Cung cấp thông tin để quản trị viên xác minh chủ tài khoản và cấp mã khôi phục.</p><form method="post" class="stack"><input type="hidden" name="csrf" value="${sessionScope.csrf}"><label>Tên đăng nhập<input name="username" maxlength="100" required></label><label>Thông tin liên hệ và xác minh<textarea name="note" maxlength="500" placeholder="Email, số điện thoại đã đăng ký" required></textarea></label><button>Gửi yêu cầu</button></form><a href="${base}/reset">Tôi đã có mã khôi phục</a>

</section></div>
<%@ include file="footer.jspf" %>
