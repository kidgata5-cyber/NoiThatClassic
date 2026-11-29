document.addEventListener("click", (event) => {
  const items = document.querySelector("[data-order-items]");
  if (items && event.target.closest("[data-add-item]") && items.children.length < 30) {
    const line = items.firstElementChild.cloneNode(true);
    line.querySelector("select").value = "";
    line.querySelector("input").value = "1";
    items.append(line);
  }
  const remove = event.target.closest("[data-remove-item]");
  if (remove && items && items.children.length > 1) remove.closest(".counter-item").remove();
  const confirmButton = event.target.closest("[data-confirm]");
  if (confirmButton && !window.confirm(confirmButton.dataset.confirm)) {
    event.preventDefault();
  }
  if (event.target.closest("[data-print]")) {
    window.print();
  }
});

const stockSelect = document.querySelector("[data-stock-select]");
const stockExpected = document.querySelector("[data-stock-expected]");
if (stockSelect && stockExpected) {
  stockSelect.addEventListener("change", () => {
    const selectedOption = stockSelect.selectedOptions[0];
    stockExpected.value = selectedOption ? selectedOption.dataset.stock : "0";
  });
}

const currentPath = location.pathname.replace(/\/$/, "");
document.querySelectorAll(".sidebar a").forEach((link) => {
  const area = currentPath.substring(0, currentPath.lastIndexOf("/") + 1);
  const isOrderList = (currentPath.endsWith("/account") || currentPath.endsWith("/staff")) && link.pathname === currentPath + "/orders";
  const isProductForm = currentPath.endsWith("/manager/product") && link.pathname === area + "products";
  if (link.pathname === currentPath || isOrderList || isProductForm) link.setAttribute("aria-current", "page");
});

// Menu điều hướng trên điện thoại.
const navToggle = document.querySelector(".nav-toggle");
const mainNavigation = document.querySelector("#main-navigation");
if (navToggle && mainNavigation) {
  navToggle.addEventListener("click", () => {
    const expanded = navToggle.getAttribute("aria-expanded") !== "true";
    navToggle.setAttribute("aria-expanded", String(expanded));
    navToggle.setAttribute("aria-label", expanded ? "Đóng menu điều hướng" : "Mở menu điều hướng");
    mainNavigation.classList.toggle("is-open", expanded);
  });
  document.addEventListener("keydown", (event) => {
    if (event.key === "Escape" && navToggle.getAttribute("aria-expanded") === "true") {
      mainNavigation.classList.remove("is-open");
      navToggle.setAttribute("aria-expanded", "false");
      navToggle.setAttribute("aria-label", "Mở menu điều hướng");
      navToggle.focus();
    }
  });
}

// Thu gọn bộ lọc khi mở danh sách sản phẩm trên màn hình nhỏ.
const catalogFilters = document.querySelector(".catalog-filter-panel");
if (catalogFilters && window.matchMedia("(max-width: 900px)").matches) {
  catalogFilters.open = false;
}

// Hiện/ẩn mật khẩu chỉ thay đổi cách hiển thị tại biểu mẫu.
document.querySelectorAll("[data-toggle-password]").forEach((toggle) => {
  toggle.addEventListener("click", () => {
    const input = document.getElementById(toggle.getAttribute("aria-controls"));
    if (!input) return;
    const show = input.type === "password";
    input.type = show ? "text" : "password";
    toggle.setAttribute("aria-pressed", String(show));
    toggle.setAttribute("aria-label", show ? "Ẩn mật khẩu" : "Hiện mật khẩu");
  });
});

document.querySelectorAll("img").forEach((img) => {
  img.addEventListener("error", () => {
    const fallback = document.createElement("span");
    fallback.className = "no-image";
    fallback.textContent = "Đang cập nhật ảnh";
    img.replaceWith(fallback);
  }, { once: true });
});
