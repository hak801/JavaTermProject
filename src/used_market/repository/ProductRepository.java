package used_market.repository;

import used_market.domain.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ProductRepository {

    public ArrayList<Product> search(int categoryId, int searchType, String keyword) throws SQLException {
        ArrayList<Product> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT P.PRODUCT_ID, P.PRODUCT_NAME, P.PRICE, P.DESCRIPTION, ")
           .append("       P.SALE_STATUS, P.REG_DATE, P.SELLER_ID, P.CATEGORY_ID, ")
           .append("       M.NICKNAME AS SELLER_NICKNAME, M.REGION AS SELLER_REGION, ")
           .append("       C.CATEGORY_NAME ")
           .append("FROM PRODUCT P ")
           .append("JOIN MEMBER M ON P.SELLER_ID = M.MEMBER_ID ")
           .append("JOIN CATEGORY C ON P.CATEGORY_ID = C.CATEGORY_ID ")
           .append("WHERE 1 = 1 ");

        if (categoryId > 0) {
            sql.append("AND P.CATEGORY_ID = ? ");
        }

        String trimmed = keyword == null ? "" : keyword.trim();
        if (!trimmed.isEmpty()) {
            switch (searchType) {
                case 0:
                    sql.append("AND LOWER(P.PRODUCT_NAME) LIKE LOWER(?) ");
                    break;
                case 1:
                    sql.append("AND (LOWER(M.NICKNAME) LIKE LOWER(?) OR LOWER(P.SELLER_ID) LIKE LOWER(?)) ");
                    break;
                case 2:
                    sql.append("AND LOWER(M.REGION) LIKE LOWER(?) ");
                    break;
                case 3:
                    sql.append("AND LOWER(P.SALE_STATUS) LIKE LOWER(?) ");
                    break;
                default:
                    sql.append("AND LOWER(P.PRODUCT_NAME) LIKE LOWER(?) ");
                    break;
            }
        }
        sql.append("ORDER BY P.PRODUCT_ID DESC");

        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (categoryId > 0) {
                pstmt.setInt(idx++, categoryId);
            }
            if (!trimmed.isEmpty()) {
                String pattern = "%" + trimmed + "%";
                pstmt.setString(idx++, pattern);
                if (searchType == 1) {
                    pstmt.setString(idx++, pattern);
                }
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public ArrayList<Product> findBySeller(String sellerId) throws SQLException {
        ArrayList<Product> list = new ArrayList<>();
        String sql = "SELECT P.PRODUCT_ID, P.PRODUCT_NAME, P.PRICE, P.DESCRIPTION, " +
                     "       P.SALE_STATUS, P.REG_DATE, P.SELLER_ID, P.CATEGORY_ID, " +
                     "       M.NICKNAME AS SELLER_NICKNAME, M.REGION AS SELLER_REGION, " +
                     "       C.CATEGORY_NAME " +
                     "FROM PRODUCT P " +
                     "JOIN MEMBER M ON P.SELLER_ID = M.MEMBER_ID " +
                     "JOIN CATEGORY C ON P.CATEGORY_ID = C.CATEGORY_ID " +
                     "WHERE P.SELLER_ID = ? " +
                     "ORDER BY P.PRODUCT_ID DESC";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, sellerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Product findById(int productId) throws SQLException {
        String sql = "SELECT P.PRODUCT_ID, P.PRODUCT_NAME, P.PRICE, P.DESCRIPTION, " +
                     "       P.SALE_STATUS, P.REG_DATE, P.SELLER_ID, P.CATEGORY_ID, " +
                     "       M.NICKNAME AS SELLER_NICKNAME, M.REGION AS SELLER_REGION, " +
                     "       C.CATEGORY_NAME " +
                     "FROM PRODUCT P " +
                     "JOIN MEMBER M ON P.SELLER_ID = M.MEMBER_ID " +
                     "JOIN CATEGORY C ON P.CATEGORY_ID = C.CATEGORY_ID " +
                     "WHERE P.PRODUCT_ID = ?";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, productId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public void insert(Product product) throws SQLException {
        String sql = "INSERT INTO PRODUCT (PRODUCT_ID, PRODUCT_NAME, PRICE, DESCRIPTION, SALE_STATUS, REG_DATE, SELLER_ID, CATEGORY_ID) " +
                     "VALUES (SEQ_PRODUCT.NEXTVAL, ?, ?, ?, ?, SYSDATE, ?, ?)";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, product.getProductName());
            pstmt.setLong(2, product.getPrice());
            pstmt.setString(3, product.getDescription());
            pstmt.setString(4, product.getSaleStatus());
            pstmt.setString(5, product.getSellerId());
            pstmt.setInt(6, product.getCategoryId());
            pstmt.executeUpdate();
        }
    }

    public void update(Product product) throws SQLException {
        String sql = "UPDATE PRODUCT " +
                     "SET PRODUCT_NAME = ?, PRICE = ?, DESCRIPTION = ?, SALE_STATUS = ?, CATEGORY_ID = ? " +
                     "WHERE PRODUCT_ID = ? AND SELLER_ID = ?";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, product.getProductName());
            pstmt.setLong(2, product.getPrice());
            pstmt.setString(3, product.getDescription());
            pstmt.setString(4, product.getSaleStatus());
            pstmt.setInt(5, product.getCategoryId());
            pstmt.setInt(6, product.getProductId());
            pstmt.setString(7, product.getSellerId());
            pstmt.executeUpdate();
        }
    }

    public void delete(int productId, String sellerId) throws SQLException {
        String sql = "DELETE FROM PRODUCT WHERE PRODUCT_ID = ? AND SELLER_ID = ?";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, productId);
            pstmt.setString(2, sellerId);
            pstmt.executeUpdate();
        }
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setProductId(rs.getInt("PRODUCT_ID"));
        p.setProductName(rs.getString("PRODUCT_NAME"));
        p.setPrice(rs.getLong("PRICE"));
        p.setDescription(rs.getString("DESCRIPTION"));
        p.setSaleStatus(rs.getString("SALE_STATUS"));
        p.setRegDate(rs.getDate("REG_DATE"));
        p.setSellerId(rs.getString("SELLER_ID"));
        p.setCategoryId(rs.getInt("CATEGORY_ID"));
        p.setSellerNickname(rs.getString("SELLER_NICKNAME"));
        p.setSellerRegion(rs.getString("SELLER_REGION"));
        p.setCategoryName(rs.getString("CATEGORY_NAME"));
        return p;
    }
}
