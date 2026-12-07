package used_market.repository;

import used_market.domain.Wish;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class WishRepository {

    public ArrayList<Wish> findByMember(String memberId) throws SQLException {
        ArrayList<Wish> list = new ArrayList<>();
        String sql = "SELECT W.PRODUCT_ID, W.MEMBER_ID, W.WISH_DATE, " +
                     "       P.PRODUCT_NAME, C.CATEGORY_NAME, P.PRICE, P.SALE_STATUS, " +
                     "       P.SELLER_ID, M.NICKNAME AS SELLER_NICKNAME " +
                     "FROM WISH W " +
                     "JOIN PRODUCT P ON W.PRODUCT_ID = P.PRODUCT_ID " +
                     "JOIN CATEGORY C ON P.CATEGORY_ID = C.CATEGORY_ID " +
                     "JOIN MEMBER M ON P.SELLER_ID = M.MEMBER_ID " +
                     "WHERE W.MEMBER_ID = ? " +
                     "ORDER BY W.WISH_DATE DESC, W.PRODUCT_ID DESC";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, memberId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Wish w = new Wish();
                    w.setProductId(rs.getInt("PRODUCT_ID"));
                    w.setMemberId(rs.getString("MEMBER_ID"));
                    w.setWishDate(rs.getDate("WISH_DATE"));
                    w.setProductName(rs.getString("PRODUCT_NAME"));
                    w.setCategoryName(rs.getString("CATEGORY_NAME"));
                    w.setPrice(rs.getLong("PRICE"));
                    w.setSaleStatus(rs.getString("SALE_STATUS"));
                    w.setSellerId(rs.getString("SELLER_ID"));
                    w.setSellerNickname(rs.getString("SELLER_NICKNAME"));
                    list.add(w);
                }
            }
        }
        return list;
    }

    public boolean exists(int productId, String memberId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM WISH WHERE PRODUCT_ID = ? AND MEMBER_ID = ?";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, productId);
            pstmt.setString(2, memberId);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void insert(int productId, String memberId) throws SQLException {
        String sql = "INSERT INTO WISH (PRODUCT_ID, MEMBER_ID, WISH_DATE) VALUES (?, ?, SYSDATE)";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, productId);
            pstmt.setString(2, memberId);
            pstmt.executeUpdate();
        }
    }

    public void delete(int productId, String memberId) throws SQLException {
        String sql = "DELETE FROM WISH WHERE PRODUCT_ID = ? AND MEMBER_ID = ?";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, productId);
            pstmt.setString(2, memberId);
            pstmt.executeUpdate();
        }
    }
}
