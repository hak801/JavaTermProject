package used_market.view;

import used_market.domain.ChatRoom;
import used_market.domain.Message;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

public class ChatPan extends JPanel {
    private static final String[] ROOM_HEADER = {"방번호", "상품명", "상대방", "역할", "상태", "개설일자"};
    private static final String[] MSG_HEADER = {"발신자", "메시지 내용", "전송일시"};

    private DefaultTableModel roomModel;
    private JTable roomTable;
    private DefaultTableModel msgModel;
    private JTable msgTable;

    private final JLabel lblCurrentRoom = new JLabel("좌측에서 채팅방을 선택해 주세요.");
    private final JTextField tfMessage = new JTextField(28);
    private final JButton btnSend = new JButton("전송");
    private final JButton btnRefresh = new JButton("새로고침");
    private final JButton btnDeleteRoom = new JButton("채팅방 삭제");

    private ArrayList<ChatRoom> roomList = new ArrayList<>();
    private ArrayList<Message> messageList = new ArrayList<>();
    private String currentMemberId = "";
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public ChatPan() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));
    }

    public void initView() {

        JPanel leftPan = new JPanel(new BorderLayout(6, 6));
        leftPan.setBorder(new TitledBorder("참여 중인 채팅방"));
        roomModel = new DefaultTableModel(ROOM_HEADER, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        roomTable = new JTable(roomModel);
        roomTable.setRowHeight(24);
        roomTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        leftPan.add(new JScrollPane(roomTable), BorderLayout.CENTER);

        JPanel leftBtnPan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        leftBtnPan.add(btnRefresh);
        leftBtnPan.add(btnDeleteRoom);
        leftPan.add(leftBtnPan, BorderLayout.SOUTH);

        JPanel rightPan = new JPanel(new BorderLayout(6, 6));
        rightPan.setBorder(new TitledBorder("대화 내역"));
        lblCurrentRoom.setBorder(new EmptyBorder(4, 6, 4, 6));
        lblCurrentRoom.setFont(new Font("맑은 고딕", Font.BOLD, 12));
        rightPan.add(lblCurrentRoom, BorderLayout.NORTH);

        msgModel = new DefaultTableModel(MSG_HEADER, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        msgTable = new JTable(msgModel);
        msgTable.setRowHeight(24);
        msgTable.getColumnModel().getColumn(0).setPreferredWidth(90);
        msgTable.getColumnModel().getColumn(1).setPreferredWidth(260);
        msgTable.getColumnModel().getColumn(2).setPreferredWidth(135);
        rightPan.add(new JScrollPane(msgTable), BorderLayout.CENTER);

        JPanel sendPan = new JPanel(new BorderLayout(6, 0));
        sendPan.add(tfMessage, BorderLayout.CENTER);
        sendPan.add(btnSend, BorderLayout.EAST);
        rightPan.add(sendPan, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPan, rightPan);
        splitPane.setDividerLocation(420);
        add(splitPane, BorderLayout.CENTER);
    }

    public void setCurrentMemberId(String currentMemberId) {
        this.currentMemberId = currentMemberId;
    }

    public void setRoomList(ArrayList<ChatRoom> roomList) {
        this.roomList = roomList;
    }

    public void putRoomList() {
        roomModel.setRowCount(0);
        for (ChatRoom room : roomList) {
            boolean isBuyer = currentMemberId.equals(room.getBuyerId());
            String role = isBuyer ? "구매희망" : "판매자";
            String partner = isBuyer ? room.getSellerNickname() : room.getBuyerNickname();
            roomModel.addRow(new Object[]{
                    room.getChatRoomId(),
                    room.getProductName(),
                    partner,
                    role,
                    room.getSaleStatus(),
                    room.getCreatedDate()
            });
        }
    }

    public void selectRoomById(int chatRoomId) {
        for (int i = 0; i < roomList.size(); i++) {
            if (roomList.get(i).getChatRoomId() == chatRoomId) {
                roomTable.setRowSelectionInterval(i, i);
                return;
            }
        }
    }

    public void setMessageList(ChatRoom room, ArrayList<Message> messageList) {
        this.messageList = messageList;
        msgModel.setRowCount(0);
        if (room == null) {
            lblCurrentRoom.setText("좌측에서 채팅방을 선택해 주세요.");
            return;
        }
        boolean isBuyer = currentMemberId.equals(room.getBuyerId());
        String partner = isBuyer ? room.getSellerNickname() : room.getBuyerNickname();
        lblCurrentRoom.setText("[" + room.getChatRoomId() + "번방] " + room.getProductName() + "  |  상대방: " + partner);

        for (Message m : this.messageList) {
            String senderLabel = currentMemberId.equals(m.getSenderId())
                    ? m.getSenderNickname() + " (나)"
                    : m.getSenderNickname();
            String timeStr = m.getSentAt() == null ? "" : sdf.format(m.getSentAt());
            msgModel.addRow(new Object[]{senderLabel, m.getContent(), timeStr});
        }
        if (msgTable.getRowCount() > 0) {
            msgTable.scrollRectToVisible(msgTable.getCellRect(msgTable.getRowCount() - 1, 0, true));
        }
    }

    public ChatRoom getSelectedRoom() {
        int row = roomTable.getSelectedRow();
        if (row < 0 || row >= roomList.size()) {
            return null;
        }
        return roomList.get(row);
    }

    public String getMessageText() {
        return tfMessage.getText().trim();
    }

    public void clearMessageInput() {
        tfMessage.setText("");
    }

    public JTable getRoomTable() {
        return roomTable;
    }

    public JTextField getTfMessage() {
        return tfMessage;
    }

    public JButton getBtnSend() {
        return btnSend;
    }

    public JButton getBtnRefresh() {
        return btnRefresh;
    }

    public JButton getBtnDeleteRoom() {
        return btnDeleteRoom;
    }
}
