<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<div class="page-heading"><h1>Quản lý danh mục</h1></div>
<form method="post" class="panel filter-bar"><input type="hidden" name="csrf" value="${sessionScope.csrf}"><label>Danh mục mới<input name="name" maxlength="100" required></label><button>Thêm danh mục +</button></form>
<div class="table-wrap"><table><thead><tr><th>Danh mục</th><th>Số sản phẩm đang bán</th><th>Cập nhật</th></tr></thead><tbody><c:forEach items="${categories}" var="d"><tr><td><c:out value="${d.tenDanhMuc}"/></td><td>${d.soSanPham}</td><td><form method="post"><input type="hidden" name="csrf" value="${sessionScope.csrf}"><input type="hidden" name="id" value="${d.maDanhMuc}"><label class="sr-only" for="category-${d.maDanhMuc}">Tên danh mục</label><input id="category-${d.maDanhMuc}" name="name" maxlength="100" value='<c:out value="${d.tenDanhMuc}"/>' required><button>Lưu</button><button class="danger" name="action" value="delete" formnovalidate data-confirm="Xóa danh mục này?">Xóa</button></form></td></tr></c:forEach></tbody></table></div>
<%@ include file="footer.jspf" %>
