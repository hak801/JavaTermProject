package used_market.repository;

import used_market.domain.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class CategoryRepository {

    public ArrayList<Category> findAll() throws SQLException {
        ArrayList<Category> list = new ArrayList<>();
        String sql = "SELECT CATEGORY_ID, CATEGORY_NAME FROM CATEGORY ORDER BY CATEGORY_ID ASC";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Category(rs.getInt("CATEGORY_ID"), rs.getString("CATEGORY_NAME")));
            }
        }
        return list;
    }

    public void insert(String categoryName) throws SQLException {
        String sql = "INSERT INTO CATEGORY (CATEGORY_ID, CATEGORY_NAME) VALUES (SEQ_CATEGORY.NEXTVAL, ?)";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, categoryName);
            pstmt.executeUpdate();
        }
    }

    public void update(int categoryId, String categoryName) throws SQLException {
        String sql = "UPDATE CATEGORY SET CATEGORY_NAME = ? WHERE CATEGORY_ID = ?";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, categoryName);
            pstmt.setInt(2, categoryId);
            pstmt.executeUpdate();
        }
    }

    public void delete(int categoryId) throws SQLException {
        String sql = "DELETE FROM CATEGORY WHERE CATEGORY_ID = ?";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, categoryId);
            pstmt.executeUpdate();
        }
    }
}
