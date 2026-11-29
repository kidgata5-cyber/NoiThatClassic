package vn.classic.model;

import java.io.Serializable;

public record Account(int id, String username, String role, String displayName, Integer customerId,
                      int version) implements Serializable {
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public String getDisplayName() { return displayName; }
    public Integer getCustomerId() { return customerId; }
    public String getRoleLabel() {
        return switch (role) { case "admin" -> "Admin"; case "manager" -> "Quản lý";
            case "staff" -> "Nhân viên"; default -> "Khách hàng"; };
    }
}
