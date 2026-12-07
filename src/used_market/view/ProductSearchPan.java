package used_market.view;

import used_market.domain.Category;
import used_market.domain.Product;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class ProductSearchPan extends JPanel {
    private static final String[] HEADER = {
            "상품번호", "카테고리", "상품명", "가격", "판매상태", "판매자", "지역", "등록일자"
    };
    private static final String[] SEARCH_TYPES = {"상품명", "판매자", "지역", "판매상태"};

    private final JComboBox<Category> comboCategory = new JComboBox<>();
    private final JComboBox<String> comboSearchType = new JComboBox<>(SEARCH_TYPES);
    private final JTextField tfSearch = new JTextField(18);
    private final JButton btnSearch = new JButton("검색");
    private final JButton btnReset = new JButton("전체보기");

    private DefaultTableModel model;
    private JTable table;
    private final JTextArea taDescription = new JTextArea(3, 50);

    private final JButton btnWish = new JButton("찜하기");
    private final JButton btnChat = new JButton("채팅 문의");
    private final JButton btnBuy = new JButton("구매(거래확정)");

    private ArrayList<Product> productList = new ArrayList<>();
    private final NumberFormat nf = NumberFormat.getNumberInstance(Locale.KOREA);

    public ProductSearchPan() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));
    }

    public void initView() {

        JPanel topPan = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        topPan.add(new JLabel("카테고리:"));
        comboCategory.setPreferredSize(new Dimension(130, 26));
        topPan.add(comboCategory);
        topPan.add(new JLabel("검색기준:"));
        topPan.add(comboSearchType);
        topPan.add(tfSearch);
        topPan.add(btnSearch);
        topPan.add(btnReset);
        add(topPan, BorderLayout.NORTH);

        model = new DefaultTableModel(HEADER, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.getColumnModel().getColumn(0).setPreferredWidth(65);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(230);
        table.getColumnModel().getColumn(3).setPreferredWidth(95);
        table.getColumnModel().getColumn(4).setPreferredWidth(70);
        table.getColumnModel().getColumn(5).setPreferredWidth(90);
        table.getColumnModel().getColumn(6).setPreferredWidth(110);
        table.getColumnModel().getColumn(7).setPreferredWidth(90);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Product selected = getSelectedProduct();
                if (selected != null) {
                    taDescription.setText(
                            "[상품명] " + selected.getProductName() +
                            "  |  [판매자] " + selected.getSellerNickname() + " (" + selected.getSellerId() + ")" +
                            "  |  [가격] " + nf.format(selected.getPrice()) + "원\n" +
                            "[설명] " + (selected.getDescription() == null ? "" : selected.getDescription())
                    );
                } else {
                    taDescription.setText("");
                }
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPan = new JPanel(new BorderLayout(8, 8));
        taDescription.setEditable(false);
        taDescription.setLineWrap(true);
        taDescription.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(taDescription);
        descScroll.setBorder(new TitledBorder("선택 상품 상세 정보"));
        bottomPan.add(descScroll, BorderLayout.CENTER);

        JPanel actionPan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        actionPan.add(btnWish);
        actionPan.add(btnChat);
        actionPan.add(btnBuy);
        bottomPan.add(actionPan, BorderLayout.SOUTH);

        add(bottomPan, BorderLayout.SOUTH);
        putSearchResult();
    }

    public void setCategories(ArrayList<Category> categories) {
        Category prev = (Category) comboCategory.getSelectedItem();
        comboCategory.removeAllItems();
        comboCategory.addItem(new Category(0, "전체"));
        for (Category c : categories) {
            comboCategory.addItem(c);
        }
        if (prev != null) {
            comboCategory.setSelectedItem(prev);
        }
    }

    public void setProductList(ArrayList<Product> productList) {
        this.productList = productList;
    }

    public void putSearchResult() {
        model.setRowCount(0);
        for (Product p : productList) {
            model.addRow(new Object[]{
                    p.getProductId(),
                    p.getCategoryName(),
                    p.getProductName(),
                    nf.format(p.getPrice()) + "원",
                    p.getSaleStatus(),
                    p.getSellerNickname(),
                    p.getSellerRegion(),
                    p.getRegDate()
            });
        }
        taDescription.setText("");
    }

    public int getSelectedCategoryId() {
        Category c = (Category) comboCategory.getSelectedItem();
        return c == null ? 0 : c.getCategoryId();
    }

    public int getSearchType() {
        return comboSearchType.getSelectedIndex();
    }

    public String getSearchWord() {
        return tfSearch.getText().trim();
    }

    public void resetSearchFilter() {
        if (comboCategory.getItemCount() > 0) {
            comboCategory.setSelectedIndex(0);
        }
        comboSearchType.setSelectedIndex(0);
        tfSearch.setText("");
    }

    public Product getSelectedProduct() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= productList.size()) {
            return null;
        }
        return productList.get(row);
    }

    public JTextField getTfSearch() {
        return tfSearch;
    }

    public JButton getBtnSearch() {
        return btnSearch;
    }

    public JButton getBtnReset() {
        return btnReset;
    }

    public JButton getBtnWish() {
        return btnWish;
    }

    public JButton getBtnChat() {
        return btnChat;
    }

    public JButton getBtnBuy() {
        return btnBuy;
    }
}
