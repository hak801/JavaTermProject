package used_market.repository;

import used_market.domain.Member;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MemberRepository {

    public Member login(String memberId, String password) throws SQLException {
        String sql = "SELECT MEMBER_ID, PASSWORD, NAME, NICKNAME, PHONE, REGION, MANNER_SCORE, JOIN_DATE " +
                     "FROM MEMBER WHERE MEMBER_ID = ? AND PASSWORD = ?";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, memberId);
            pstmt.setString(2, password);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public Member findById(String memberId) throws SQLException {
        String sql = "SELECT MEMBER_ID, PASSWORD, NAME, NICKNAME, PHONE, REGION, MANNER_SCORE, JOIN_DATE " +
                     "FROM MEMBER WHERE MEMBER_ID = ?";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, memberId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean existsById(String memberId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM MEMBER WHERE MEMBER_ID = ?";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, memberId);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean existsByNickname(String nickname, String excludeMemberId) throws SQLException {
        String sql = excludeMemberId == null
                ? "SELECT COUNT(*) FROM MEMBER WHERE NICKNAME = ?"
                : "SELECT COUNT(*) FROM MEMBER WHERE NICKNAME = ? AND MEMBER_ID <> ?";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nickname);
            if (excludeMemberId != null) {
                pstmt.setString(2, excludeMemberId);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void insert(Member member) throws SQLException {
        String sql = "INSERT INTO MEMBER (MEMBER_ID, PASSWORD, NAME, NICKNAME, PHONE, REGION, MANNER_SCORE, JOIN_DATE) " +
                     "VALUES (?, ?, ?, ?, ?, ?, 3.0, SYSDATE)";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, member.getMemberId());
            pstmt.setString(2, member.getPassword());
            pstmt.setString(3, member.getName());
            pstmt.setString(4, member.getNickname());
            pstmt.setString(5, member.getPhone());
            pstmt.setString(6, member.getRegion());
            pstmt.executeUpdate();
        }
    }

    public void update(Member member) throws SQLException {
        String sql = "UPDATE MEMBER SET PASSWORD = ?, NAME = ?, NICKNAME = ?, PHONE = ?, REGION = ? " +
                     "WHERE MEMBER_ID = ?";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, member.getPassword());
            pstmt.setString(2, member.getName());
            pstmt.setString(3, member.getNickname());
            pstmt.setString(4, member.getPhone());
            pstmt.setString(5, member.getRegion());
            pstmt.setString(6, member.getMemberId());
            pstmt.executeUpdate();
        }
    }

    public void delete(String memberId) throws SQLException {
        String sql = "DELETE FROM MEMBER WHERE MEMBER_ID = ?";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, memberId);
            pstmt.executeUpdate();
        }
    }

    private Member mapRow(ResultSet rs) throws SQLException {
        return new Member(
                rs.getString("MEMBER_ID"),
                rs.getString("PASSWORD"),
                rs.getString("NAME"),
                rs.getString("NICKNAME"),
                rs.getString("PHONE"),
                rs.getString("REGION"),
                rs.getDouble("MANNER_SCORE"),
                rs.getDate("JOIN_DATE")
        );
    }
}
