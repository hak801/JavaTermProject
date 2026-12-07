package used_market.view;

import used_market.domain.MannerReview;
import used_market.domain.Trade;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class TradeReviewPan extends JPanel {
    private static final String[] TRADE_HEADER = {
            "거래번호", "구분", "상품명", "거래금액", "거래상대", "거래일자"
    };
    private static final String[] RECEIVED_HEADER = {
            "평가번호", "거래번호", "상품명", "작성자", "점수", "평가내용", "작성일자"
    };
    private static final String[] WRITTEN_HEADER = {
            "평가번호", "거래번호", "상품명", "평가대상", "점수", "평가내용", "작성일자"
    };
    private static final Integer[] SCORE_OPTIONS = {5, 4, 3, 2, 1};

    private DefaultTableModel tradeModel;
    private JTable tradeTable;

    private final JLabel lblSelectedTrade = new JLabel("위 거래 목록에서 평가할 거래를 선택하세요.");
    private final JComboBox<Integer> comboScore = new JComboBox<>(SCORE_OPTIONS);
    private final JTextField tfReviewContent = new JTextField(32);
    private final JButton btnSubmitReview = new JButton("매너평가 등록");

    private DefaultTableModel receivedModel;
    private JTable receivedTable;
    private DefaultTableModel writtenModel;
    private JTable writtenTable;
    private final JButton btnEditReview = new JButton("작성한 평가 수정");
    private final JButton btnDeleteReview = new JButton("작성한 평가 삭제");

    private ArrayList<Trade> tradeList = new ArrayList<>();
    private ArrayList<MannerReview> receivedList = new ArrayList<>();
    private ArrayList<MannerReview> writtenList = new ArrayList<>();
    private String currentMemberId = "";
    private final NumberFormat nf = NumberFormat.getNumberInstance(Locale.KOREA);

    public TradeReviewPan() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));
    }

    public void initView() {

        JPanel topWrapper = new JPanel(new BorderLayout(6, 6));
        topWrapper.setBorder(new TitledBorder("내 거래 내역 (구매 / 판매)"));

        tradeModel = new DefaultTableModel(TRADE_HEADER, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tradeTable = new JTable(tradeModel);
        tradeTable.setRowHeight(23);
        tradeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tradeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Trade t = getSelectedTrade();
                if (t == null) {
                    lblSelectedTrade.setText("위 거래 목록에서 평가할 거래를 선택하세요.");
                } else {
                    boolean isBuyer = currentMemberId.equals(t.getBuyerId());
                    String targetNick = isBuyer ? t.getSellerNickname() : t.getBuyerNickname();
                    lblSelectedTrade.setText(
                            "선택 거래 #" + t.getTradeId() + " (" + t.getProductName() + ") → 평가 대상: " + targetNick);
                }
            }
        });
        JScrollPane tradeScroll = new JScrollPane(tradeTable);
        tradeScroll.setPreferredSize(new Dimension(800, 145));
        topWrapper.add(tradeScroll, BorderLayout.CENTER);

        JPanel reviewForm = new JPanel(new BorderLayout(6, 4));
        reviewForm.setBorder(new EmptyBorder(4, 2, 2, 2));
        lblSelectedTrade.setForeground(new Color(40, 70, 130));
        reviewForm.add(lblSelectedTrade, BorderLayout.NORTH);

        JPanel inputRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        inputRow.add(new JLabel("점수(1~5):"));
        inputRow.add(comboScore);
        inputRow.add(new JLabel("평가내용:"));
        inputRow.add(tfReviewContent);
        inputRow.add(btnSubmitReview);
        reviewForm.add(inputRow, BorderLayout.CENTER);

        topWrapper.add(reviewForm, BorderLayout.SOUTH);
        add(topWrapper, BorderLayout.NORTH);

        JTabbedPane reviewTabs = new JTabbedPane();

        receivedModel = new DefaultTableModel(RECEIVED_HEADER, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        receivedTable = new JTable(receivedModel);
        receivedTable.setRowHeight(23);
        receivedTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        reviewTabs.add("내가 받은 매너평가", new JScrollPane(receivedTable));

        JPanel writtenPan = new JPanel(new BorderLayout(6, 6));
        writtenModel = new DefaultTableModel(WRITTEN_HEADER, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        writtenTable = new JTable(writtenModel);
        writtenTable.setRowHeight(23);
        writtenTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        writtenPan.add(new JScrollPane(writtenTable), BorderLayout.CENTER);

        JPanel writtenBtnPan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        writtenBtnPan.add(btnEditReview);
        writtenBtnPan.add(btnDeleteReview);
        writtenPan.add(writtenBtnPan, BorderLayout.SOUTH);

        reviewTabs.add("내가 작성한 매너평가 (수정/삭제)", writtenPan);
        add(reviewTabs, BorderLayout.CENTER);
    }

    public void setCurrentMemberId(String currentMemberId) {
        this.currentMemberId = currentMemberId;
    }

    public void setTradeList(ArrayList<Trade> tradeList) {
        this.tradeList = tradeList;
        tradeModel.setRowCount(0);
        for (Trade t : tradeList) {
            boolean isBuyer = currentMemberId.equals(t.getBuyerId());
            String role = isBuyer ? "구매" : "판매";
            String partner = isBuyer ? t.getSellerNickname() : t.getBuyerNickname();
            tradeModel.addRow(new Object[]{
                    t.getTradeId(),
                    role,
                    t.getProductName(),
                    nf.format(t.getTradePrice()) + "원",
                    partner,
                    t.getTradeDate()
            });
        }
        lblSelectedTrade.setText("위 거래 목록에서 평가할 거래를 선택하세요.");
    }

    public void setReceivedList(ArrayList<MannerReview> list) {
        this.receivedList = list;
        receivedModel.setRowCount(0);
        for (MannerReview r : receivedList) {
            receivedModel.addRow(new Object[]{
                    r.getReviewId(),
                    r.getTradeId(),
                    r.getProductName(),
                    r.getWriterNickname(),
                    r.getScore() + "점",
                    r.getContent(),
                    r.getCreatedDate()
            });
        }
    }

    public void setWrittenList(ArrayList<MannerReview> list) {
        this.writtenList = list;
        writtenModel.setRowCount(0);
        for (MannerReview r : writtenList) {
            writtenModel.addRow(new Object[]{
                    r.getReviewId(),
                    r.getTradeId(),
                    r.getProductName(),
                    r.getTargetNickname(),
                    r.getScore() + "점",
                    r.getContent(),
                    r.getCreatedDate()
            });
        }
    }

    public Trade getSelectedTrade() {
        int row = tradeTable.getSelectedRow();
        if (row < 0 || row >= tradeList.size()) {
            return null;
        }
        return tradeList.get(row);
    }

    public MannerReview getSelectedWrittenReview() {
        int row = writtenTable.getSelectedRow();
        if (row < 0 || row >= writtenList.size()) {
            return null;
        }
        return writtenList.get(row);
    }

    public int getReviewScore() {
        Integer score = (Integer) comboScore.getSelectedItem();
        return score == null ? 5 : score;
    }

    public String getReviewContent() {
        return tfReviewContent.getText().trim();
    }

    public void clearReviewInput() {
        comboScore.setSelectedIndex(0);
        tfReviewContent.setText("");
    }

    public JButton getBtnSubmitReview() {
        return btnSubmitReview;
    }

    public JButton getBtnEditReview() {
        return btnEditReview;
    }

    public JButton getBtnDeleteReview() {
        return btnDeleteReview;
    }
}
