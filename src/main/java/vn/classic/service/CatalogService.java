package vn.classic.service;

import vn.classic.dao.*;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

/** Chức năng: danh mục và tra cứu sản phẩm. */
public final class CatalogService {
    private CatalogService() {}
    public static List<Map<String,Object>> categories() throws SQLException {
        return CategoryDAO.listWithCounts();
    }
    public static List<Map<String,Object>> products(String search, int category, BigDecimal min, BigDecimal max, String sort) throws SQLException {
        return ProductDAO.search(search, category, min, max, sort);
    }
    public static Map<String,String> settings() throws SQLException {
        Map<String,String> result = new LinkedHashMap<>();
        for (var r : SettingDAO.findAll()) result.put((String)r.get("ten"),(String)r.get("giaTri"));
        return result;
    }

    public static Map<String, Object> productDetail(int productId) throws SQLException {
        return ProductDAO.findPublicById(productId);
    }

    public static List<Map<String, Object>> reviews(int productId) throws SQLException {
        return ReviewDAO.findByProduct(productId);
    }

    public static List<Map<String, Object>> managedProducts() throws SQLException {
        return ProductDAO.findAllForManagement();
    }

    public static Map<String, Object> managedProduct(int productId) throws SQLException {
        return ProductDAO.findById(productId);
    }

    public static List<Map<String, Object>> inventoryProducts() throws SQLException {
        return ProductDAO.findAllByName();
    }

    public static List<Map<String, Object>> stock(String search) throws SQLException {
        return ProductDAO.searchStock(search);
    }
}
