package used_market.repository;

import used_market.domain.Trade;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class TradeRepository {

    public ArrayList<Trade> findByMember(String memberId) throws SQLException {
        ArrayList<Trade> list = new ArrayList<>();
        String sql = "SELECT T.TRADE_ID, T.TRADE_PRICE, T.TRADE_DATE, T.BUYER_ID, T.PRODUCT_ID, " +
                     "       P.PRODUCT_NAME, P.SELLER_ID, " +
                     "       MS.NICKNAME AS SELLER_NICKNAME, MB.NICKNAME AS BUYER_NICKNAME " +
                     "FROM TRADE T " +
                     "JOIN PRODUCT P ON T.PRODUCT_ID = P.PRODUCT_ID " +
                     "JOIN MEMBER MS ON P.SELLER_ID = MS.MEMBER_ID " +
                     "JOIN MEMBER MB ON T.BUYER_ID = MB.MEMBER_ID " +
                     "WHERE T.BUYER_ID = ? OR P.SELLER_ID = ? " +
                     "ORDER BY T.TRADE_DATE DESC, T.TRADE_ID DESC";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, memberId);
            pstmt.setString(2, memberId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Trade t = new Trade();
                    t.setTradeId(rs.getInt("TRADE_ID"));
                    t.setTradePrice(rs.getLong("TRADE_PRICE"));
                    t.setTradeDate(rs.getDate("TRADE_DATE"));
                    t.setBuyerId(rs.getString("BUYER_ID"));
                    t.setProductId(rs.getInt("PRODUCT_ID"));
                    t.setProductName(rs.getString("PRODUCT_NAME"));
                    t.setSellerId(rs.getString("SELLER_ID"));
                    t.setSellerNickname(rs.getString("SELLER_NICKNAME"));
                    t.setBuyerNickname(rs.getString("BUYER_NICKNAME"));
                    list.add(t);
                }
            }
        }
        return list;
    }

    public boolean existsByProduct(int productId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM TRADE WHERE PRODUCT_ID = ?";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, productId);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void createTrade(String buyerId, int productId, long tradePrice) throws SQLException {
        String checkSql = "SELECT SELLER_ID, SALE_STATUS FROM PRODUCT WHERE PRODUCT_ID = ? FOR UPDATE";
        String insertSql = "INSERT INTO TRADE (TRADE_ID, TRADE_PRICE, TRADE_DATE, BUYER_ID, PRODUCT_ID) " +
                           "VALUES (SEQ_TRADE.NEXTVAL, ?, SYSDATE, ?, ?)";
        String updateSql = "UPDATE PRODUCT SET SALE_STATUS = '판매완료' WHERE PRODUCT_ID = ?";

        Connection conn = null;
        try {
            conn = JDBCConnecter.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, productId);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("존재하지 않는 상품입니다.");
                    }
                    String sellerId = rs.getString("SELLER_ID");
                    String status = rs.getString("SALE_STATUS");
                    if (buyerId.equals(sellerId)) {
                        throw new SQLException("본인이 등록한 상품은 구매할 수 없습니다.");
                    }
                    if ("판매완료".equals(status)) {
                        throw new SQLException("이미 판매가 완료된 상품입니다.");
                    }
                }
            }

            try (PreparedStatement insStmt = conn.prepareStatement(insertSql)) {
                insStmt.setLong(1, tradePrice);
                insStmt.setString(2, buyerId);
                insStmt.setInt(3, productId);
                insStmt.executeUpdate();
            }

            try (PreparedStatement updStmt = conn.prepareStatement(updateSql)) {
                updStmt.setInt(1, productId);
                updStmt.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }
}
