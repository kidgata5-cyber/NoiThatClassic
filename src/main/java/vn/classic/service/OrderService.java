package vn.classic.service;

import vn.classic.dao.*;

import vn.classic.db.Db;
import vn.classic.model.Account;
import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

/** Chức năng: giỏ hàng, đặt hàng, đánh giá và yêu cầu đổi trả. */
public final class OrderService {
    public record Item(int product, int quantity) {}
    public static final Map<String,String> STATUSES = Collections.unmodifiableMap(new LinkedHashMap<>(Map.of(
        "CHO_XAC_NHAN","Chờ xác nhận","DA_XAC_NHAN","Đã xác nhận","DANG_GIAO","Đang giao","DA_GIAO","Đã giao","DA_HUY","Đã hủy")));
    private OrderService() {}

    public static List<Map<String,Object>> cart(int customer) throws SQLException {
        return CartDAO.listItems(customer);
    }

    private static int lockCart(Connection c, int customer) throws SQLException {
        if (CustomerDAO.lockById(c, customer).isEmpty())
            throw new IllegalArgumentException("Không tìm thấy khách hàng.");
        var carts = CartDAO.findByCustomerId(c, customer);
        return carts.isEmpty() ? CartDAO.insert(c, customer)
            : (int)carts.getFirst().get("maGioHang");
    }

    public static void changeCart(Account actor, int product, int quantity, boolean add) throws SQLException {
        Db.transaction(c -> {
            int cart = lockCart(c,actor.customerId());
            var old = CartDAO.findLine(c, cart, product);
            int next = quantity + (add && !old.isEmpty() ? (int)old.getFirst().get("soLuong") : 0);
            if (!add && quantity == 0) {
                CartDAO.deleteLine(c, cart, product);
                return null;
            }
            var stock = ProductDAO.findAvailableStock(c, product);
            if (stock.isEmpty() || next < 1 || next > 999 || next > (int)stock.getFirst().get("soLuongTon"))
                throw new IllegalArgumentException("Số lượng vượt tồn kho hoặc sản phẩm đã ngừng bán.");
            if (old.isEmpty()) CartDAO.insertLine(c, cart, product, next);
            else CartDAO.updateLine(c, next, cart, product);
            return null;
        });
    }

    public static int checkout(Account actor, String key, String recipient, String phone, String address) throws SQLException {
        return Db.transaction(c -> {
            int cart = lockCart(c,actor.customerId());
            var existing = OrderDAO.findCustomerCheckout(c, key, actor.customerId());
            if (!existing.isEmpty()) return (int)existing.getFirst().get("maDonHang");
            var lines = CartDAO.listCheckoutLines(c, cart);
            if (lines.isEmpty()) throw new IllegalArgumentException("Giỏ hàng đang trống.");
            int order = createHeader(c,actor.customerId(),null,key,recipient,phone,address);
            for (var line : lines) addLine(c,actor.id(),order,(int)line.get("maSanPham"),(int)line.get("soLuong"));
            CartDAO.clear(c, cart);
            AccountService.audit(c,actor.id(),"Đặt hàng","Đơn hàng #"+order);
            return order;
        });
    }

    public static int staffOrder(Account actor, int customer, List<Item> items, String key,
                                 String recipient, String phone, String address) throws SQLException {
        return Db.transaction(c -> {
            lockCart(c,customer);
            var existing = OrderDAO.findStaffCheckout(c, key, actor.id());
            if (!existing.isEmpty()) return (int)existing.getFirst().get("maDonHang");
            int order = createHeader(c,customer,actor.id(),key,recipient,phone,address);
            if(items.isEmpty()||items.size()>30)throw new IllegalArgumentException("Chọn từ 1–30 dòng sản phẩm.");
            Map<Integer,Integer> quantities=new TreeMap<>();
            for(Item item:items){
                if(item.product()<1||item.quantity()<1||item.quantity()>999)throw new IllegalArgumentException("Dòng sản phẩm không hợp lệ.");
                quantities.merge(item.product(),item.quantity(),Integer::sum);
            }
            for(var item:quantities.entrySet())addLine(c,actor.id(),order,item.getKey(),item.getValue());
            AccountService.audit(c,actor.id(),"Tạo đơn tại quầy","Đơn hàng #"+order);
            return order;
        });
    }

    private static int createHeader(Connection c, int customer, Integer employee, String key,
                                    String recipient, String phone, String address) throws SQLException {
        return OrderDAO.insert(c, customer, employee, key, recipient, phone, address);
    }

    private static void addLine(Connection c, int actor, int order, int product, int quantity) throws SQLException {
        var stock = ProductDAO.lockById(c, product);
        if (stock.isEmpty() || !Boolean.TRUE.equals(stock.getFirst().get("dangBan")) || quantity < 1 ||
            quantity > 999 || (int)stock.getFirst().get("soLuongTon") < quantity)
            throw new IllegalArgumentException("Sản phẩm #"+product+" không đủ tồn kho.");
        var row = stock.getFirst();
        ProductDAO.decreaseStock(c, quantity, product);
        OrderDAO.insertLine(c, order, product, quantity, (BigDecimal) row.get("giaBan"), (BigDecimal) row.get("giaVon"));
        movement(c,actor,product,"BAN_HANG",-quantity,(int)row.get("soLuongTon")-quantity,"Đơn #"+order);
    }

    public static List<Map<String,Object>> list(Integer customer, String status, String search) throws SQLException {
        return OrderDAO.list(customer, status, search);
    }

    public static Map<String,Object> detail(int id, Integer customer) throws SQLException {
        var order = OrderDAO.findDetail(id, customer);
        if (order.isEmpty()) throw new IllegalArgumentException("Đơn hàng không tồn tại.");
        return order;
    }

    public static List<Map<String,Object>> lines(int order) throws SQLException {
        return OrderDAO.listLines(order);
    }

    public static void transition(Account actor, int id, String next) throws SQLException {
        Db.transaction(c -> {
            var orders = OrderDAO.lockById(c, id);
            if (orders.isEmpty()) throw new IllegalArgumentException("Đơn hàng không tồn tại.");
            var order = orders.getFirst();
            String previous = (String)order.get("trangThaiDon");
            boolean customer = actor.role().equals("customer");
            if (customer && (!Objects.equals(actor.customerId(),order.get("maKhachHang")) ||
                !previous.equals("CHO_XAC_NHAN") || !next.equals("DA_HUY")))
                throw new IllegalArgumentException("Chỉ được hủy đơn của mình đang chờ xác nhận.");
            String expected = switch (previous) {
                case "CHO_XAC_NHAN" -> "DA_XAC_NHAN"; case "DA_XAC_NHAN" -> "DANG_GIAO";
                case "DANG_GIAO" -> "DA_GIAO"; default -> "";
            };
            boolean cancel = next.equals("DA_HUY") && Set.of("CHO_XAC_NHAN","DA_XAC_NHAN").contains(previous);
            if (!next.equals(expected) && !cancel) throw new IllegalArgumentException("Trạng thái đơn hàng đã thay đổi hoặc bước chuyển không hợp lệ.");
            if (cancel) {
                for (var line : OrderDAO.listStockLines(c, id)) {
                    int product = (int)line.get("maSanPham"), quantity = (int)line.get("soLuongDat");
                    var stock = ProductDAO.lockStock(c, product).getFirst();
                    ProductDAO.increaseStock(c, quantity, product);
                    movement(c,actor.id(),product,"HUY_DON",quantity,(int)stock.get("soLuongTon")+quantity,"Hủy đơn #"+id);
                }
            }
            OrderDAO.updateStatus(c, next, customer?null:actor.id(), id);
            AccountService.audit(c,actor.id(),"Cập nhật đơn","Đơn #"+id+": "+previous+" → "+next);
            return null;
        });
    }

    public static void review(Account actor, int product, int stars, String content) throws SQLException {
        Db.transaction(c -> {
            CustomerDAO.lockById(c, actor.customerId());
            var owned = ReviewDAO.findDeliveredPurchase(c, actor.customerId(), product);
            if (owned.isEmpty()) throw new IllegalArgumentException("Bạn cần nhận sản phẩm trước khi đánh giá.");
            int changed = ReviewDAO.update(c, stars, content, actor.customerId(), product);
            if (changed == 0) ReviewDAO.insert(c, actor.customerId(), product, stars, content);
            return null;
        });
    }

    public static void requestReturn(Account actor, int line, String reason) throws SQLException {
        Db.transaction(c -> {
            var rows = ReturnDAO.lockDeliveredPurchase(c, line, actor.customerId());
            if (rows.isEmpty()) throw new IllegalArgumentException("Chỉ được yêu cầu đổi trả sản phẩm trong đơn đã nhận.");
            if (!ReturnDAO.findByOrderLine(c, line).isEmpty())
                throw new IllegalArgumentException("Sản phẩm này đã có yêu cầu đổi trả.");
            ReturnDAO.insert(c, line, reason);
            AccountService.audit(c,actor.id(),"Yêu cầu đổi trả","Chi tiết đơn #"+line);
            return null;
        });
    }

    public static void movement(Connection c, Integer actor, int product, String type, int delta, int stock, String note) throws SQLException {
        InventoryDAO.insertMovement(c, product, actor, type, delta, stock, note);
    }

    public static BigDecimal total(List<Map<String,Object>> lines) {
        return lines.stream().map(r -> (BigDecimal)r.get("thanhTien")).reduce(BigDecimal.ZERO,BigDecimal::add);
    }

    public static boolean checkoutKeyUsed(String key) throws SQLException {
        return !OrderDAO.findByCheckoutKey(key).isEmpty();
    }

    public static List<Map<String, Object>> purchaseHistory(int customerId) throws SQLException {
        return OrderDAO.purchaseHistory(customerId);
    }
}
