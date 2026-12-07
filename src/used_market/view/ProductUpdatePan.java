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

public class ProductUpdatePan extends JPanel {
    private static final String[] HEADER = {
            "상품번호", "카테고리", "상품명", "가격", "판매상태", "등록일자"
    };
    private static final String[] STATUS_OPTIONS = {"판매중", "예약중", "판매완료"};

    private DefaultTableModel model;
    private JTable table;

    private final JTextField tfId = new JTextField(8);
    private final JComboBox<Category> comboCategory = new JComboBox<>();
    private final JTextField tfName = new JTextField(20);
    private final JTextField tfPrice = new JTextField(12);
    private final JComboBox<String> comboStatus = new JComboBox<>(STATUS_OPTIONS);
    private final JTextArea taDescription = new JTextArea(3, 35);
    private final JButton btnUpdate = new JButton("상품 수정");
    private final JButton btnDelete = new JButton("상품 삭제");

    private ArrayList<Product> productList = new ArrayList<>();
    private final NumberFormat nf = NumberFormat.getNumberInstance(Locale.KOREA);

    public ProductUpdatePan() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));
    }

    public void initView() {
        JLabel guide = new JLabel("※ 내가 등록한 상품 목록 — 1클릭: 수정 정보 불러오기 / 더블클릭: 상품 삭제");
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

        JPanel formPan = new JPanel(new GridBagLayout());
        formPan.setBorder(new TitledBorder("내 상품 수정 / 삭제"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        tfId.setEditable(false);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPan.add(new JLabel("상품번호"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.3;
        formPan.add(tfId, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formPan.add(new JLabel("카테고리 *"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5;
        formPan.add(comboCategory, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPan.add(new JLabel("상품명 *"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.5;
        formPan.add(tfName, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formPan.add(new JLabel("가격(원) *"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.3;
        formPan.add(tfPrice, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPan.add(new JLabel("판매상태 *"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.3;
        formPan.add(comboStatus, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formPan.add(new JLabel("상품설명"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1.0;
        taDescription.setLineWrap(true);
        taDescription.setWrapStyleWord(true);
        formPan.add(new JScrollPane(taDescription), gbc);

        JPanel btnPan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPan.add(btnDelete);
        btnPan.add(btnUpdate);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 4;
        formPan.add(btnPan, gbc);

        add(formPan, BorderLayout.SOUTH);
        putSearchResult();
    }

    public void setCategories(ArrayList<Category> categories) {
        Category prev = (Category) comboCategory.getSelectedItem();
        comboCategory.removeAllItems();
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
                    p.getRegDate()
            });
        }
    }

    public void setTextField(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= productList.size()) {
            return;
        }
        Product p = productList.get(rowIndex);
        tfId.setText(String.valueOf(p.getProductId()));
        tfName.setText(p.getProductName());
        tfPrice.setText(String.valueOf(p.getPrice()));
        taDescription.setText(p.getDescription() == null ? "" : p.getDescription());
        comboStatus.setSelectedItem(p.getSaleStatus());
        for (int i = 0; i < comboCategory.getItemCount(); i++) {
            if (comboCategory.getItemAt(i).getCategoryId() == p.getCategoryId()) {
                comboCategory.setSelectedIndex(i);
                break;
            }
        }
    }

    public Product buildUpdatedProduct(String sellerId) throws IllegalArgumentException {
        String idStr = tfId.getText().trim();
        if (idStr.isEmpty()) {
            throw new IllegalArgumentException("수정할 상품을 테이블에서 먼저 선택해 주세요.");
        }
        Category cat = (Category) comboCategory.getSelectedItem();
        if (cat == null) {
            throw new IllegalArgumentException("카테고리를 선택해 주세요.");
        }
        String name = tfName.getText().trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("상품명을 입력해 주세요.");
        }
        long price;
        try {
            price = Long.parseLong(tfPrice.getText().trim().replace(",", ""));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("가격은 숫자로 입력해 주세요.");
        }
        if (price < 0) {
            throw new IllegalArgumentException("가격은 0원 이상이어야 합니다.");
        }

        Product p = new Product();
        p.setProductId(Integer.parseInt(idStr));
        p.setCategoryId(cat.getCategoryId());
        p.setProductName(name);
        p.setPrice(price);
        p.setSaleStatus((String) comboStatus.getSelectedItem());
        p.setDescription(taDescription.getText().trim());
        p.setSellerId(sellerId);
        return p;
    }

    public Product getProductAt(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= productList.size()) {
            return null;
        }
        return productList.get(rowIndex);
    }

    public Product getSelectedProduct() {
        return getProductAt(table.getSelectedRow());
    }

    public void clearInput() {
        tfId.setText("");
        tfName.setText("");
        tfPrice.setText("");
        taDescription.setText("");
    }

    public JTable getTable() {
        return table;
    }

    public JButton getBtnUpdate() {
        return btnUpdate;
    }

    public JButton getBtnDelete() {
        return btnDelete;
    }
}
