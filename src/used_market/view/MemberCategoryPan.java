package used_market.view;

import used_market.domain.Category;
import used_market.domain.Member;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class MemberCategoryPan extends JPanel {
    private static final String[] CAT_HEADER = {"카테고리번호", "카테고리명"};

    private final JTextField tfId = new JTextField(16);
    private final JPasswordField pfPw = new JPasswordField(16);
    private final JTextField tfName = new JTextField(16);
    private final JTextField tfNickname = new JTextField(16);
    private final JTextField tfPhone = new JTextField(16);
    private final JTextField tfRegion = new JTextField(16);
    private final JTextField tfManner = new JTextField(16);
    private final JTextField tfJoinDate = new JTextField(16);
    private final JButton btnUpdateMember = new JButton("내 정보 수정");
    private final JButton btnDeleteMember = new JButton("회원 탈퇴");

    private DefaultTableModel catModel;
    private JTable catTable;
    private final JTextField tfCatId = new JTextField(6);
    private final JTextField tfCatName = new JTextField(14);
    private final JButton btnCatInsert = new JButton("추가");
    private final JButton btnCatUpdate = new JButton("수정");
    private final JButton btnCatDelete = new JButton("삭제");

    private ArrayList<Category> categoryList = new ArrayList<>();

    public MemberCategoryPan() {
        setLayout(new GridLayout(1, 2, 12, 0));
        setBorder(new EmptyBorder(10, 10, 10, 10));
    }

    public void initView() {

        JPanel memberPan = new JPanel(new BorderLayout(8, 8));
        memberPan.setBorder(new TitledBorder("내 정보 관리 (회원 CRUD)"));

        tfId.setEditable(false);
        tfManner.setEditable(false);
        tfJoinDate.setEditable(false);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        String[] labels = {"회원아이디", "비밀번호 *", "이름 *", "닉네임 *", "전화번호 *", "지역 *", "매너점수", "가입일자"};
        JComponent[] fields = {tfId, pfPw, tfName, tfNickname, tfPhone, tfRegion, tfManner, tfJoinDate};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0.0;
            form.add(new JLabel(labels[i]), gbc);
            gbc.gridx = 1; gbc.weightx = 1.0;
            form.add(fields[i], gbc);
        }
        memberPan.add(form, BorderLayout.NORTH);

        JPanel memberBtnPan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        memberBtnPan.add(btnDeleteMember);
        memberBtnPan.add(btnUpdateMember);
        memberPan.add(memberBtnPan, BorderLayout.SOUTH);

        JPanel catPan = new JPanel(new BorderLayout(8, 8));
        catPan.setBorder(new TitledBorder("카테고리 관리 (카테고리 CRUD)"));

        catModel = new DefaultTableModel(CAT_HEADER, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        catTable = new JTable(catModel);
        catTable.setRowHeight(24);
        catTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        catTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Category selected = getSelectedCategory();
                if (selected != null) {
                    tfCatId.setText(String.valueOf(selected.getCategoryId()));
                    tfCatName.setText(selected.getCategoryName());
                }
            }
        });
        catPan.add(new JScrollPane(catTable), BorderLayout.CENTER);

        JPanel catBottom = new JPanel(new BorderLayout(6, 6));
        JPanel catInput = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        tfCatId.setEditable(false);
        catInput.add(new JLabel("번호:"));
        catInput.add(tfCatId);
        catInput.add(new JLabel("카테고리명:"));
        catInput.add(tfCatName);
        catBottom.add(catInput, BorderLayout.CENTER);

        JPanel catBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        catBtns.add(btnCatInsert);
        catBtns.add(btnCatUpdate);
        catBtns.add(btnCatDelete);
        catBottom.add(catBtns, BorderLayout.SOUTH);
        catPan.add(catBottom, BorderLayout.SOUTH);

        add(memberPan);
        add(catPan);
    }

    public void setMember(Member m) {
        if (m == null) return;
        tfId.setText(m.getMemberId());
        pfPw.setText(m.getPassword());
        tfName.setText(m.getName());
        tfNickname.setText(m.getNickname());
        tfPhone.setText(m.getPhone());
        tfRegion.setText(m.getRegion());
        tfManner.setText(String.format("%.1f / 5.0", m.getMannerScore()));
        tfJoinDate.setText(m.getJoinDate() == null ? "" : m.getJoinDate().toString());
    }

    public Member buildUpdatedMember() throws IllegalArgumentException {
        String pw = new String(pfPw.getPassword()).trim();
        String name = tfName.getText().trim();
        String nickname = tfNickname.getText().trim();
        String phone = tfPhone.getText().trim();
        String region = tfRegion.getText().trim();

        if (pw.isEmpty() || name.isEmpty() || nickname.isEmpty() || phone.isEmpty() || region.isEmpty()) {
            throw new IllegalArgumentException("모든 필수 항목(*)을 입력해 주세요.");
        }

        Member m = new Member();
        m.setMemberId(tfId.getText().trim());
        m.setPassword(pw);
        m.setName(name);
        m.setNickname(nickname);
        m.setPhone(phone);
        m.setRegion(region);
        return m;
    }

    public void setCategoryList(ArrayList<Category> list) {
        this.categoryList = list;
        catModel.setRowCount(0);
        for (Category c : list) {
            catModel.addRow(new Object[]{c.getCategoryId(), c.getCategoryName()});
        }
    }

    public Category getSelectedCategory() {
        int row = catTable.getSelectedRow();
        if (row < 0 || row >= categoryList.size()) {
            return null;
        }
        return categoryList.get(row);
    }

    public String getCategoryNameInput() {
        return tfCatName.getText().trim();
    }

    public void clearCategoryInput() {
        tfCatId.setText("");
        tfCatName.setText("");
    }

    public JButton getBtnUpdateMember() {
        return btnUpdateMember;
    }

    public JButton getBtnDeleteMember() {
        return btnDeleteMember;
    }

    public JButton getBtnCatInsert() {
        return btnCatInsert;
    }

    public JButton getBtnCatUpdate() {
        return btnCatUpdate;
    }

    public JButton getBtnCatDelete() {
        return btnCatDelete;
    }
}
