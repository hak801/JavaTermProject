package used_market.repository;

import used_market.domain.MannerReview;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class MannerReviewRepository {

    public ArrayList<MannerReview> findReceivedByMember(String memberId) throws SQLException {
        return findByColumn("R.TARGET_ID", memberId);
    }

    public ArrayList<MannerReview> findWrittenByMember(String memberId) throws SQLException {
        return findByColumn("R.WRITER_ID", memberId);
    }

    private ArrayList<MannerReview> findByColumn(String column, String memberId) throws SQLException {
        ArrayList<MannerReview> list = new ArrayList<>();
        String sql = "SELECT R.REVIEW_ID, R.SCORE, R.CONTENT, R.CREATED_DATE, " +
                     "       R.WRITER_ID, R.TARGET_ID, R.TRADE_ID, " +
                     "       MW.NICKNAME AS WRITER_NICKNAME, MT.NICKNAME AS TARGET_NICKNAME, " +
                     "       P.PRODUCT_NAME " +
                     "FROM MANNER_REVIEW R " +
                     "JOIN MEMBER MW ON R.WRITER_ID = MW.MEMBER_ID " +
                     "JOIN MEMBER MT ON R.TARGET_ID = MT.MEMBER_ID " +
                     "JOIN TRADE T ON R.TRADE_ID = T.TRADE_ID " +
                     "JOIN PRODUCT P ON T.PRODUCT_ID = P.PRODUCT_ID " +
                     "WHERE " + column + " = ? " +
                     "ORDER BY R.CREATED_DATE DESC, R.REVIEW_ID DESC";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, memberId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    MannerReview r = new MannerReview();
                    r.setReviewId(rs.getInt("REVIEW_ID"));
                    r.setScore(rs.getInt("SCORE"));
                    r.setContent(rs.getString("CONTENT"));
                    r.setCreatedDate(rs.getDate("CREATED_DATE"));
                    r.setWriterId(rs.getString("WRITER_ID"));
                    r.setTargetId(rs.getString("TARGET_ID"));
                    r.setTradeId(rs.getInt("TRADE_ID"));
                    r.setWriterNickname(rs.getString("WRITER_NICKNAME"));
                    r.setTargetNickname(rs.getString("TARGET_NICKNAME"));
                    r.setProductName(rs.getString("PRODUCT_NAME"));
                    list.add(r);
                }
            }
        }
        return list;
    }

    public boolean existsByTradeAndWriter(int tradeId, String writerId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM MANNER_REVIEW WHERE TRADE_ID = ? AND WRITER_ID = ?";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, tradeId);
            pstmt.setString(2, writerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void insert(MannerReview review) throws SQLException {
        String insertSql = "INSERT INTO MANNER_REVIEW (REVIEW_ID, SCORE, CONTENT, CREATED_DATE, WRITER_ID, TARGET_ID, TRADE_ID) " +
                           "VALUES (SEQ_MANNER_REVIEW.NEXTVAL, ?, ?, SYSDATE, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = JDBCConnecter.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                pstmt.setInt(1, review.getScore());
                pstmt.setString(2, review.getContent());
                pstmt.setString(3, review.getWriterId());
                pstmt.setString(4, review.getTargetId());
                pstmt.setInt(5, review.getTradeId());
                pstmt.executeUpdate();
            }

            recalculateMannerScore(conn, review.getTargetId());
            conn.commit();
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    public void update(int reviewId, String writerId, String targetId, int score, String content) throws SQLException {
        String updateSql = "UPDATE MANNER_REVIEW SET SCORE = ?, CONTENT = ? WHERE REVIEW_ID = ? AND WRITER_ID = ?";
        Connection conn = null;
        try {
            conn = JDBCConnecter.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
                pstmt.setInt(1, score);
                pstmt.setString(2, content);
                pstmt.setInt(3, reviewId);
                pstmt.setString(4, writerId);
                pstmt.executeUpdate();
            }

            recalculateMannerScore(conn, targetId);
            conn.commit();
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    public void delete(int reviewId, String writerId, String targetId) throws SQLException {
        String deleteSql = "DELETE FROM MANNER_REVIEW WHERE REVIEW_ID = ? AND WRITER_ID = ?";
        Connection conn = null;
        try {
            conn = JDBCConnecter.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(deleteSql)) {
                pstmt.setInt(1, reviewId);
                pstmt.setString(2, writerId);
                pstmt.executeUpdate();
            }

            recalculateMannerScore(conn, targetId);
            conn.commit();
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    private void recalculateMannerScore(Connection conn, String targetId) throws SQLException {
        String sql = "UPDATE MEMBER " +
                     "SET MANNER_SCORE = NVL((SELECT ROUND(AVG(SCORE), 1) FROM MANNER_REVIEW WHERE TARGET_ID = ?), 3.0) " +
                     "WHERE MEMBER_ID = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, targetId);
            pstmt.setString(2, targetId);
            pstmt.executeUpdate();
        }
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
