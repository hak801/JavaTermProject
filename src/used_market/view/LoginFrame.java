package used_market.view;

import used_market.domain.Member;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final JTextField tfId = new JTextField(16);
    private final JPasswordField pfPw = new JPasswordField(16);
    private final JButton btnLogin = new JButton("로그인");
    private final JButton btnSignUp = new JButton("회원가입");

    public LoginFrame() {
        initView();
    }

    private void initView() {
        JPanel root = new JPanel(new BorderLayout(10, 14));
        root.setBorder(new EmptyBorder(24, 30, 20, 30));

        JLabel lblTitle = new JLabel("중고거래 플랫폼", SwingConstants.CENTER);
        lblTitle.setFont(new Font("맑은 고딕", Font.BOLD, 22));
        root.add(lblTitle, BorderLayout.NORTH);

        JPanel formPan = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        formPan.add(new JLabel("회원아이디"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPan.add(tfId, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        formPan.add(new JLabel("비밀번호"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPan.add(pfPw, gbc);

        JLabel lblHint = new JLabel("샘플 계정: user01 / 1234 (user01~user04)", SwingConstants.CENTER);
        lblHint.setForeground(Color.GRAY);
        lblHint.setFont(new Font("맑은 고딕", Font.PLAIN, 11));
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        formPan.add(lblHint, gbc);

        root.add(formPan, BorderLayout.CENTER);

        JPanel btnPan = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        btnLogin.setPreferredSize(new Dimension(110, 34));
        btnSignUp.setPreferredSize(new Dimension(110, 34));
        btnPan.add(btnLogin);
        btnPan.add(btnSignUp);
        root.add(btnPan, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(btnLogin);
    }

    public String getMemberId() {
        return tfId.getText().trim();
    }

    public String getPassword() {
        return new String(pfPw.getPassword()).trim();
    }

    public JButton getBtnLogin() {
        return btnLogin;
    }

    public JButton getBtnSignUp() {
        return btnSignUp;
    }

    public Member showSignUpDialog() {
        JTextField tfNewId = new JTextField(16);
        JPasswordField pfNewPw = new JPasswordField(16);
        JTextField tfName = new JTextField(16);
        JTextField tfNickname = new JTextField(16);
        JTextField tfPhone = new JTextField(16);
        JTextField tfRegion = new JTextField(16);

        JPanel panel = new JPanel(new GridLayout(6, 2, 8, 8));
        panel.add(new JLabel("회원아이디 *"));
        panel.add(tfNewId);
        panel.add(new JLabel("비밀번호 *"));
        panel.add(pfNewPw);
        panel.add(new JLabel("이름 *"));
        panel.add(tfName);
        panel.add(new JLabel("닉네임 *"));
        panel.add(tfNickname);
        panel.add(new JLabel("전화번호 * (예: 010-1234-5678)"));
        panel.add(tfPhone);
        panel.add(new JLabel("지역 * (예: 서울시 강남구)"));
        panel.add(tfRegion);

        int result = JOptionPane.showConfirmDialog(
                this, panel, "회원가입", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return null;
        }

        Member member = new Member();
        member.setMemberId(tfNewId.getText().trim());
        member.setPassword(new String(pfNewPw.getPassword()).trim());
        member.setName(tfName.getText().trim());
        member.setNickname(tfNickname.getText().trim());
        member.setPhone(tfPhone.getText().trim());
        member.setRegion(tfRegion.getText().trim());
        return member;
    }
}
