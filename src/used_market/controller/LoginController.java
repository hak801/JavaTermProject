package used_market.controller;

import used_market.domain.Member;
import used_market.repository.JDBCConnecter;
import used_market.repository.MemberRepository;
import used_market.view.LoginFrame;
import used_market.view.center.SetFrame;

import javax.swing.*;
import java.sql.SQLException;

public class LoginController {
    private final LoginFrame loginFrame;
    private final MemberRepository memberRepo = new MemberRepository();

    public LoginController() {
        loginFrame = new LoginFrame();
        bindEvents();
        SetFrame.setFrame(loginFrame, "중고거래 플랫폼 - 로그인", 400, 260);
    }

    private void bindEvents() {
        loginFrame.getBtnLogin().addActionListener(e -> handleLogin());
        loginFrame.getBtnSignUp().addActionListener(e -> handleSignUp());
    }

    private void handleLogin() {
        String id = loginFrame.getMemberId();
        String pw = loginFrame.getPassword();
        if (id.isEmpty() || pw.isEmpty()) {
            JOptionPane.showMessageDialog(loginFrame, "회원아이디와 비밀번호를 입력해 주세요.", "입력 확인", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Member member = memberRepo.login(id, pw);
            if (member == null) {
                JOptionPane.showMessageDialog(loginFrame, "아이디 또는 비밀번호가 일치하지 않습니다.", "로그인 실패", JOptionPane.WARNING_MESSAGE);
                return;
            }
            loginFrame.dispose();
            new MainController(member);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    loginFrame,
                    "DB 연결 또는 로그인 처리 중 오류가 발생했습니다.\n" +
                    "접속 URL: " + JDBCConnecter.getUrl() + "\n" +
                    "접속 계정: " + JDBCConnecter.getUser() + "\n" +
                    "사유: " + ex.getMessage(),
                    "DB 오류", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleSignUp() {
        Member newMember = loginFrame.showSignUpDialog();
        if (newMember == null) {
            return;
        }
        if (newMember.getMemberId().isEmpty() || newMember.getPassword().isEmpty()
                || newMember.getName().isEmpty() || newMember.getNickname().isEmpty()
                || newMember.getPhone().isEmpty() || newMember.getRegion().isEmpty()) {
            JOptionPane.showMessageDialog(loginFrame, "모든 항목을 빠짐없이 입력해 주세요.", "입력 확인", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (memberRepo.existsById(newMember.getMemberId())) {
                JOptionPane.showMessageDialog(loginFrame, "이미 사용 중인 회원아이디입니다.", "중복 확인", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (memberRepo.existsByNickname(newMember.getNickname(), null)) {
                JOptionPane.showMessageDialog(loginFrame, "이미 사용 중인 닉네임입니다.", "중복 확인", JOptionPane.WARNING_MESSAGE);
                return;
            }
            memberRepo.insert(newMember);
            JOptionPane.showMessageDialog(
                    loginFrame,
                    "회원가입이 완료되었습니다! (초기 매너점수: 3.0)\n가입한 계정으로 로그인해 주세요.",
                    "회원가입 완료", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    loginFrame,
                    "회원가입 처리 중 오류가 발생했습니다.\n사유: " + ex.getMessage(),
                    "DB 오류", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SetFrame.applySystemLookAndFeel();
        SwingUtilities.invokeLater(LoginController::new);
    }
}
