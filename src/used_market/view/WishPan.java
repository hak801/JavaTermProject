package used_market.view;

import used_market.domain.Wish;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class WishPan extends JPanel {
    private static final String[] HEADER = {
            "상품번호", "카테고리", "상품명", "가격", "판매상태", "판매자", "찜일자"
    };

    private DefaultTableModel model;
    private JTable table;
    private final JButton btnRemoveWish = new JButton("찜 해제");
    private final JButton btnChat = new JButton("채팅 문의");
    private final JButton btnBuy = new JButton("구매(거래확정)");

    private ArrayList<Wish> wishList = new ArrayList<>();
    private final NumberFormat nf = NumberFormat.getNumberInstance(Locale.KOREA);

    public WishPan() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));
    }

    public void initView() {
        JLabel guide = new JLabel("※ 내가 찜한 상품 목록 — 더블클릭하거나 '찜 해제' 버튼으로 찜을 취소할 수 있습니다.");
        guide.setForeground(new Color(60, 80, 120));
        add(guide, BorderLayout.NORTH);

        model = new DefaultTableModel(HEADER, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btnPan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        btnPan.add(btnRemoveWish);
        btnPan.add(btnChat);
        btnPan.add(btnBuy);
        add(btnPan, BorderLayout.SOUTH);

        putSearchResult();
    }

    public void setWishList(ArrayList<Wish> wishList) {
        this.wishList = wishList;
    }

    public void putSearchResult() {
        model.setRowCount(0);
        for (Wish w : wishList) {
            model.addRow(new Object[]{
                    w.getProductId(),
                    w.getCategoryName(),
                    w.getProductName(),
                    nf.format(w.getPrice()) + "원",
                    w.getSaleStatus(),
                    w.getSellerNickname(),
                    w.getWishDate()
            });
        }
    }

    public Wish getWishAt(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= wishList.size()) {
            return null;
        }
        return wishList.get(rowIndex);
    }

    public Wish getSelectedWish() {
        return getWishAt(table.getSelectedRow());
    }

    public JTable getTable() {
        return table;
    }

    public JButton getBtnRemoveWish() {
        return btnRemoveWish;
    }

    public JButton getBtnChat() {
        return btnChat;
    }

    public JButton getBtnBuy() {
        return btnBuy;
    }
}
