package used_market.repository;

import used_market.domain.ChatRoom;
import used_market.domain.Message;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ChatRepository {

    public ArrayList<ChatRoom> findRoomsByMember(String memberId) throws SQLException {
        ArrayList<ChatRoom> list = new ArrayList<>();
        String sql = "SELECT CR.CHAT_ROOM_ID, CR.CREATED_DATE, CR.BUYER_ID, CR.PRODUCT_ID, " +
                     "       P.PRODUCT_NAME, P.PRICE AS PRODUCT_PRICE, P.SALE_STATUS, P.SELLER_ID, " +
                     "       MS.NICKNAME AS SELLER_NICKNAME, MB.NICKNAME AS BUYER_NICKNAME " +
                     "FROM CHAT_ROOM CR " +
                     "JOIN PRODUCT P ON CR.PRODUCT_ID = P.PRODUCT_ID " +
                     "JOIN MEMBER MS ON P.SELLER_ID = MS.MEMBER_ID " +
                     "JOIN MEMBER MB ON CR.BUYER_ID = MB.MEMBER_ID " +
                     "WHERE CR.BUYER_ID = ? OR P.SELLER_ID = ? " +
                     "ORDER BY CR.CHAT_ROOM_ID DESC";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, memberId);
            pstmt.setString(2, memberId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    ChatRoom room = new ChatRoom();
                    room.setChatRoomId(rs.getInt("CHAT_ROOM_ID"));
                    room.setCreatedDate(rs.getDate("CREATED_DATE"));
                    room.setBuyerId(rs.getString("BUYER_ID"));
                    room.setProductId(rs.getInt("PRODUCT_ID"));
                    room.setProductName(rs.getString("PRODUCT_NAME"));
                    room.setProductPrice(rs.getLong("PRODUCT_PRICE"));
                    room.setSaleStatus(rs.getString("SALE_STATUS"));
                    room.setSellerId(rs.getString("SELLER_ID"));
                    room.setSellerNickname(rs.getString("SELLER_NICKNAME"));
                    room.setBuyerNickname(rs.getString("BUYER_NICKNAME"));
                    list.add(room);
                }
            }
        }
        return list;
    }

    public int findOrCreateRoom(String buyerId, int productId) throws SQLException {
        String findSql = "SELECT CHAT_ROOM_ID FROM CHAT_ROOM WHERE BUYER_ID = ? AND PRODUCT_ID = ?";
        String seqSql = "SELECT SEQ_CHAT_ROOM.NEXTVAL FROM DUAL";
        String insertSql = "INSERT INTO CHAT_ROOM (CHAT_ROOM_ID, CREATED_DATE, BUYER_ID, PRODUCT_ID) " +
                           "VALUES (?, SYSDATE, ?, ?)";

        try (Connection conn = JDBCConnecter.getConnection()) {
            try (PreparedStatement findStmt = conn.prepareStatement(findSql)) {
                findStmt.setString(1, buyerId);
                findStmt.setInt(2, productId);
                try (ResultSet rs = findStmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }

            int newRoomId;
            try (PreparedStatement seqStmt = conn.prepareStatement(seqSql);
                 ResultSet rs = seqStmt.executeQuery()) {
                rs.next();
                newRoomId = rs.getInt(1);
            }

            try (PreparedStatement insStmt = conn.prepareStatement(insertSql)) {
                insStmt.setInt(1, newRoomId);
                insStmt.setString(2, buyerId);
                insStmt.setInt(3, productId);
                insStmt.executeUpdate();
            }
            return newRoomId;
        }
    }

    public void deleteRoom(int chatRoomId) throws SQLException {
        String sql = "DELETE FROM CHAT_ROOM WHERE CHAT_ROOM_ID = ?";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, chatRoomId);
            pstmt.executeUpdate();
        }
    }

    public ArrayList<Message> findMessagesByRoom(int chatRoomId) throws SQLException {
        ArrayList<Message> list = new ArrayList<>();
        String sql = "SELECT MSG.MESSAGE_ID, MSG.CONTENT, MSG.SENT_AT, MSG.SENDER_ID, MSG.CHAT_ROOM_ID, " +
                     "       M.NICKNAME AS SENDER_NICKNAME " +
                     "FROM MESSAGE MSG " +
                     "JOIN MEMBER M ON MSG.SENDER_ID = M.MEMBER_ID " +
                     "WHERE MSG.CHAT_ROOM_ID = ? " +
                     "ORDER BY MSG.SENT_AT ASC, MSG.MESSAGE_ID ASC";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, chatRoomId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Message msg = new Message();
                    msg.setMessageId(rs.getInt("MESSAGE_ID"));
                    msg.setContent(rs.getString("CONTENT"));
                    msg.setSentAt(rs.getTimestamp("SENT_AT"));
                    msg.setSenderId(rs.getString("SENDER_ID"));
                    msg.setChatRoomId(rs.getInt("CHAT_ROOM_ID"));
                    msg.setSenderNickname(rs.getString("SENDER_NICKNAME"));
                    list.add(msg);
                }
            }
        }
        return list;
    }

    public void insertMessage(int chatRoomId, String senderId, String content) throws SQLException {
        String sql = "INSERT INTO MESSAGE (MESSAGE_ID, CONTENT, SENT_AT, SENDER_ID, CHAT_ROOM_ID) " +
                     "VALUES (SEQ_MESSAGE.NEXTVAL, ?, SYSTIMESTAMP, ?, ?)";
        try (Connection conn = JDBCConnecter.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, content);
            pstmt.setString(2, senderId);
            pstmt.setInt(3, chatRoomId);
            pstmt.executeUpdate();
        }
    }
}
