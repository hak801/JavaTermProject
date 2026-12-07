package used_market.controller;

import used_market.domain.*;
import used_market.repository.*;
import used_market.view.*;
import used_market.view.center.SetFrame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;

public class MainController extends JFrame {
    private Member loginMember;

    private final MemberRepository memberRepo = new MemberRepository();
    private final CategoryRepository categoryRepo = new CategoryRepository();
    private final ProductRepository productRepo = new ProductRepository();
    private final WishRepository wishRepo = new WishRepository();
    private final ChatRepository chatRepo = new ChatRepository();
    private final TradeRepository tradeRepo = new TradeRepository();
    private final MannerReviewRepository reviewRepo = new MannerReviewRepository();

    private final JLabel lblUserInfo = new JLabel();
    private final JButton btnLogout = new JButton("로그아웃");
    private final JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);

    private final ProductSearchPan searchPan = new ProductSearchPan();
    private final ProductInsertPan insertPan = new ProductInsertPan();
    private final ProductUpdatePan updatePan = new ProductUpdatePan();
    private final WishPan wishPan = new WishPan();
    private final ChatPan chatPan = new ChatPan();
    private final TradeReviewPan tradeReviewPan = new TradeReviewPan();
    private final MemberCategoryPan memberCatPan = new MemberCategoryPan();

    public MainController(Member loginMember) {
        this.loginMember = loginMember;
        initUI();
        bindEvents();
        refreshAllCategories();
        refreshHeader();
        refreshSearchTab();
        SetFrame.setFrame(this, "중고거래 플랫폼 - " + loginMember.getNickname(), 1020, 720);
    }

    private void initUI() {
        setLayout(new BorderLayout());

        JPanel headerPan = new JPanel(new BorderLayout());
        headerPan.setBorder(new EmptyBorder(8, 14, 8, 14));
        headerPan.setBackground(new Color(236, 243, 252));
        lblUserInfo.setFont(new Font("맑은 고딕", Font.BOLD, 13));
        lblUserInfo.setForeground(new Color(25, 45, 95));
        headerPan.add(lblUserInfo, BorderLayout.WEST);
        headerPan.add(btnLogout, BorderLayout.EAST);
        add(headerPan, BorderLayout.NORTH);

        searchPan.initView();
        insertPan.initView();
        updatePan.initView();
        wishPan.initView();
        chatPan.setCurrentMemberId(loginMember.getMemberId());
        chatPan.initView();
        tradeReviewPan.setCurrentMemberId(loginMember.getMemberId());
        tradeReviewPan.initView();
        memberCatPan.initView();

        tabbedPane.add("상품 검색", searchPan);
        tabbedPane.add("상품 등록", insertPan);
        tabbedPane.add("내 상품 수정/삭제", updatePan);
        tabbedPane.add("찜 목록", wishPan);
        tabbedPane.add("채팅", chatPan);
        tabbedPane.add("거래 및 매너평가", tradeReviewPan);
        tabbedPane.add("내 정보 / 카테고리", memberCatPan);

        add(tabbedPane, BorderLayout.CENTER);
    }

    private void bindEvents() {

        btnLogout.addActionListener(e -> {
            int ans = JOptionPane.showConfirmDialog(this, "로그아웃 하시겠습니까?", "로그아웃", JOptionPane.YES_NO_OPTION);
            if (ans == JOptionPane.YES_OPTION) {
                dispose();
                new LoginController();
            }
        });

        tabbedPane.addChangeListener(e -> refreshCurrentTab());

        searchPan.getBtnSearch().addActionListener(e -> refreshSearchTab());
        searchPan.getTfSearch().addActionListener(e -> refreshSearchTab());
        searchPan.getBtnReset().addActionListener(e -> {
            searchPan.resetSearchFilter();
            refreshSearchTab();
        });
        searchPan.getBtnWish().addActionListener(e -> handleAddWish());
        searchPan.getBtnChat().addActionListener(e -> {
            Product p = searchPan.getSelectedProduct();
            if (p == null) {
                JOptionPane.showMessageDialog(this, "채팅 문의할 상품을 선택해 주세요.");
                return;
            }
            handleStartChat(p.getProductId(), p.getSellerId());
        });
        searchPan.getBtnBuy().addActionListener(e -> {
            Product p = searchPan.getSelectedProduct();
            if (p == null) {
                JOptionPane.showMessageDialog(this, "구매할 상품을 선택해 주세요.");
                return;
            }
            handleBuyProduct(p.getProductId(), p.getProductName(), p.getSellerId(), p.getSaleStatus(), p.getPrice());
        });

        insertPan.getBtnInsert().addActionListener(e -> handleInsertProduct());

        updatePan.getTable().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = updatePan.getTable().getSelectedRow();
                if (row < 0) return;
                if (e.getClickCount() == 1) {
                    updatePan.setTextField(row);
                } else if (e.getClickCount() == 2) {
                    Product p = updatePan.getProductAt(row);
                    if (p != null) {
                        handleDeleteProduct(p);
                    }
                }
            }
        });
        updatePan.getBtnUpdate().addActionListener(e -> handleUpdateProduct());
        updatePan.getBtnDelete().addActionListener(e -> {
            Product p = updatePan.getSelectedProduct();
            if (p == null) {
                JOptionPane.showMessageDialog(this, "삭제할 상품을 먼저 선택해 주세요.");
                return;
            }
            handleDeleteProduct(p);
        });

        wishPan.getTable().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Wish w = wishPan.getSelectedWish();
                    if (w != null) {
                        handleRemoveWish(w);
                    }
                }
            }
        });
        wishPan.getBtnRemoveWish().addActionListener(e -> {
            Wish w = wishPan.getSelectedWish();
            if (w == null) {
                JOptionPane.showMessageDialog(this, "찜 해제할 상품을 선택해 주세요.");
                return;
            }
            handleRemoveWish(w);
        });
        wishPan.getBtnChat().addActionListener(e -> {
            Wish w = wishPan.getSelectedWish();
            if (w == null) {
                JOptionPane.showMessageDialog(this, "채팅 문의할 상품을 선택해 주세요.");
                return;
            }
            handleStartChat(w.getProductId(), w.getSellerId());
        });
        wishPan.getBtnBuy().addActionListener(e -> {
            Wish w = wishPan.getSelectedWish();
            if (w == null) {
                JOptionPane.showMessageDialog(this, "구매할 상품을 선택해 주세요.");
                return;
            }
            handleBuyProduct(w.getProductId(), w.getProductName(), w.getSellerId(), w.getSaleStatus(), w.getPrice());
        });

        chatPan.getRoomTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedChatMessages();
            }
        });
        chatPan.getBtnSend().addActionListener(e -> handleSendMessage());
        chatPan.getTfMessage().addActionListener(e -> handleSendMessage());
        chatPan.getBtnRefresh().addActionListener(e -> {
            ChatRoom selected = chatPan.getSelectedRoom();
            int prevId = selected == null ? -1 : selected.getChatRoomId();
            refreshChatTab(prevId);
        });
        chatPan.getBtnDeleteRoom().addActionListener(e -> handleDeleteChatRoom());

        tradeReviewPan.getBtnSubmitReview().addActionListener(e -> handleSubmitReview());
        tradeReviewPan.getBtnEditReview().addActionListener(e -> handleEditReview());
        tradeReviewPan.getBtnDeleteReview().addActionListener(e -> handleDeleteReview());

        memberCatPan.getBtnUpdateMember().addActionListener(e -> handleUpdateMember());
        memberCatPan.getBtnDeleteMember().addActionListener(e -> handleDeleteMember());
        memberCatPan.getBtnCatInsert().addActionListener(e -> handleInsertCategory());
        memberCatPan.getBtnCatUpdate().addActionListener(e -> handleUpdateCategory());
        memberCatPan.getBtnCatDelete().addActionListener(e -> handleDeleteCategory());
    }

    private void refreshHeader() {
        try {
            Member latest = memberRepo.findById(loginMember.getMemberId());
            if (latest != null) {
                this.loginMember = latest;
            }
        } catch (SQLException ignored) {
        }
        lblUserInfo.setText(String.format(
                "로그인: %s (%s)   |   지역: %s   |   매너점수: ★ %.1f / 5.0",
                loginMember.getNickname(), loginMember.getMemberId(),
                loginMember.getRegion(), loginMember.getMannerScore()
        ));
    }

    private void refreshAllCategories() {
        try {
            ArrayList<Category> categories = categoryRepo.findAll();
            searchPan.setCategories(categories);
            insertPan.setCategories(categories);
            updatePan.setCategories(categories);
            memberCatPan.setCategoryList(categories);
        } catch (SQLException e) {
            showSqlError("카테고리 목록을 불러오는 중 오류가 발생했습니다.", e);
        }
    }

    private void refreshCurrentTab() {
        refreshHeader();
        int idx = tabbedPane.getSelectedIndex();
        switch (idx) {
            case 0:
                refreshSearchTab();
                break;
            case 1:
                refreshInsertTab();
                break;
            case 2:
                refreshUpdateTab();
                break;
            case 3:
                refreshWishTab();
                break;
            case 4:
                refreshChatTab(-1);
                break;
            case 5:
                refreshTradeReviewTab();
                break;
            case 6:
                refreshMemberCategoryTab();
                break;
            default:
                break;
        }
    }

    private void refreshSearchTab() {
        try {
            ArrayList<Product> list = productRepo.search(
                    searchPan.getSelectedCategoryId(),
                    searchPan.getSearchType(),
                    searchPan.getSearchWord()
            );
            searchPan.setProductList(list);
            searchPan.putSearchResult();
        } catch (SQLException e) {
            showSqlError("상품 검색 중 오류가 발생했습니다.", e);
        }
    }

    private void refreshInsertTab() {
        try {
            ArrayList<Product> list = productRepo.search(0, 0, "");
            insertPan.setProductList(list);
            insertPan.putSearchResult();
        } catch (SQLException e) {
            showSqlError("상품 목록 조회 중 오류가 발생했습니다.", e);
        }
    }

    private void refreshUpdateTab() {
        try {
            ArrayList<Product> list = productRepo.findBySeller(loginMember.getMemberId());
            updatePan.setProductList(list);
            updatePan.putSearchResult();
            updatePan.clearInput();
        } catch (SQLException e) {
            showSqlError("내 상품 목록 조회 중 오류가 발생했습니다.", e);
        }
    }

    private void refreshWishTab() {
        try {
            ArrayList<Wish> list = wishRepo.findByMember(loginMember.getMemberId());
            wishPan.setWishList(list);
            wishPan.putSearchResult();
        } catch (SQLException e) {
            showSqlError("찜 목록 조회 중 오류가 발생했습니다.", e);
        }
    }

    private void refreshChatTab(int selectRoomId) {
        try {
            ArrayList<ChatRoom> rooms = chatRepo.findRoomsByMember(loginMember.getMemberId());
            chatPan.setRoomList(rooms);
            chatPan.putRoomList();
            if (selectRoomId > 0) {
                chatPan.selectRoomById(selectRoomId);
                loadSelectedChatMessages();
            } else {
                chatPan.setMessageList(null, new ArrayList<>());
            }
        } catch (SQLException e) {
            showSqlError("채팅방 목록 조회 중 오류가 발생했습니다.", e);
        }
    }

    private void loadSelectedChatMessages() {
        ChatRoom room = chatPan.getSelectedRoom();
        if (room == null) {
            chatPan.setMessageList(null, new ArrayList<>());
            return;
        }
        try {
            ArrayList<Message> messages = chatRepo.findMessagesByRoom(room.getChatRoomId());
            chatPan.setMessageList(room, messages);
        } catch (SQLException e) {
            showSqlError("메시지 조회 중 오류가 발생했습니다.", e);
        }
    }

    private void refreshTradeReviewTab() {
        try {
            tradeReviewPan.setTradeList(tradeRepo.findByMember(loginMember.getMemberId()));
            tradeReviewPan.setReceivedList(reviewRepo.findReceivedByMember(loginMember.getMemberId()));
            tradeReviewPan.setWrittenList(reviewRepo.findWrittenByMember(loginMember.getMemberId()));
        } catch (SQLException e) {
            showSqlError("거래 및 매너평가 조회 중 오류가 발생했습니다.", e);
        }
    }

    private void refreshMemberCategoryTab() {
        refreshHeader();
        memberCatPan.setMember(loginMember);
        refreshAllCategories();
    }

    private void handleInsertProduct() {
        try {
            Product product = insertPan.buildProduct(loginMember.getMemberId());
            productRepo.insert(product);
            insertPan.clearInput();
            refreshInsertTab();
            JOptionPane.showMessageDialog(this, "상품이 등록되었습니다.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "입력 확인", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            showSqlError("상품 등록 중 오류가 발생했습니다.", ex);
        }
    }

    private void handleUpdateProduct() {
        try {
            Product product = updatePan.buildUpdatedProduct(loginMember.getMemberId());
            if (tradeRepo.existsByProduct(product.getProductId()) && !"판매완료".equals(product.getSaleStatus())) {
                JOptionPane.showMessageDialog(
                        this, "이미 거래가 완료된 상품의 판매상태는 변경할 수 없습니다.",
                        "수정 불가", JOptionPane.WARNING_MESSAGE);
                return;
            }
            productRepo.update(product);
            refreshUpdateTab();
            JOptionPane.showMessageDialog(this, "상품 정보가 수정되었습니다.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "입력 확인", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            showSqlError("상품 수정 중 오류가 발생했습니다.", ex);
        }
    }

    private void handleDeleteProduct(Product product) {
        int ans = JOptionPane.showConfirmDialog(
                this,
                "상품번호 " + product.getProductId() + " [" + product.getProductName() + "] 상품을 삭제하시겠습니까?",
                "상품 삭제", JOptionPane.YES_NO_OPTION);
        if (ans != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            productRepo.delete(product.getProductId(), loginMember.getMemberId());
            refreshUpdateTab();
            JOptionPane.showMessageDialog(this, "상품이 삭제되었습니다.");
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 2292) {
                JOptionPane.showMessageDialog(
                        this, "이미 거래가 완료된 상품은 삭제할 수 없습니다.",
                        "삭제 불가", JOptionPane.WARNING_MESSAGE);
            } else {
                showSqlError("상품 삭제 중 오류가 발생했습니다.", ex);
            }
        }
    }

    private void handleAddWish() {
        Product p = searchPan.getSelectedProduct();
        if (p == null) {
            JOptionPane.showMessageDialog(this, "찜할 상품을 선택해 주세요.");
            return;
        }
        if (loginMember.getMemberId().equals(p.getSellerId())) {
            JOptionPane.showMessageDialog(this, "본인이 등록한 상품은 찜할 수 없습니다.");
            return;
        }
        try {
            if (wishRepo.exists(p.getProductId(), loginMember.getMemberId())) {
                JOptionPane.showMessageDialog(this, "이미 찜한 상품입니다.");
                return;
            }
            wishRepo.insert(p.getProductId(), loginMember.getMemberId());
            JOptionPane.showMessageDialog(this, "[" + p.getProductName() + "] 상품을 찜 목록에 추가했습니다.");
        } catch (SQLException ex) {
            showSqlError("찜 추가 중 오류가 발생했습니다.", ex);
        }
    }

    private void handleRemoveWish(Wish wish) {
        int ans = JOptionPane.showConfirmDialog(
                this, "[" + wish.getProductName() + "] 상품의 찜을 해제하시겠습니까?",
                "찜 해제", JOptionPane.YES_NO_OPTION);
        if (ans != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            wishRepo.delete(wish.getProductId(), loginMember.getMemberId());
            refreshWishTab();
        } catch (SQLException ex) {
            showSqlError("찜 해제 중 오류가 발생했습니다.", ex);
        }
    }

    private void handleStartChat(int productId, String sellerId) {
        if (loginMember.getMemberId().equals(sellerId)) {
            JOptionPane.showMessageDialog(this, "본인이 등록한 상품에는 구매 채팅을 개설할 수 없습니다.");
            return;
        }
        try {
            int roomId = chatRepo.findOrCreateRoom(loginMember.getMemberId(), productId);
            tabbedPane.setSelectedIndex(4);
            refreshChatTab(roomId);
        } catch (SQLException ex) {
            showSqlError("채팅방 개설 중 오류가 발생했습니다.", ex);
        }
    }

    private void handleSendMessage() {
        ChatRoom room = chatPan.getSelectedRoom();
        if (room == null) {
            JOptionPane.showMessageDialog(this, "메시지를 보낼 채팅방을 먼저 선택해 주세요.");
            return;
        }
        String content = chatPan.getMessageText();
        if (content.isEmpty()) {
            return;
        }
        try {
            chatRepo.insertMessage(room.getChatRoomId(), loginMember.getMemberId(), content);
            chatPan.clearMessageInput();
            loadSelectedChatMessages();
        } catch (SQLException ex) {
            showSqlError("메시지 전송 중 오류가 발생했습니다.", ex);
        }
    }

    private void handleDeleteChatRoom() {
        ChatRoom room = chatPan.getSelectedRoom();
        if (room == null) {
            JOptionPane.showMessageDialog(this, "삭제할 채팅방을 먼저 선택해 주세요.");
            return;
        }
        int ans = JOptionPane.showConfirmDialog(
                this,
                "[" + room.getChatRoomId() + "번방 - " + room.getProductName() + "] 채팅방과 모든 메시지를 삭제하시겠습니까?",
                "채팅방 삭제", JOptionPane.YES_NO_OPTION);
        if (ans != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            chatRepo.deleteRoom(room.getChatRoomId());
            refreshChatTab(-1);
        } catch (SQLException ex) {
            showSqlError("채팅방 삭제 중 오류가 발생했습니다.", ex);
        }
    }

    private void handleBuyProduct(int productId, String productName, String sellerId, String saleStatus, long defaultPrice) {
        if (loginMember.getMemberId().equals(sellerId)) {
            JOptionPane.showMessageDialog(this, "본인이 등록한 상품은 구매할 수 없습니다.");
            return;
        }
        if ("판매완료".equals(saleStatus)) {
            JOptionPane.showMessageDialog(this, "이미 판매가 완료된 상품입니다.");
            return;
        }

        String input = (String) JOptionPane.showInputDialog(
                this,
                "[" + productName + "] 상품의 최종 거래금액(원)을 입력하세요:",
                "구매(거래 확정)",
                JOptionPane.QUESTION_MESSAGE,
                null,
                null,
                String.valueOf(defaultPrice)
        );
        if (input == null) {
            return;
        }

        long tradePrice;
        try {
            tradePrice = Long.parseLong(input.trim().replace(",", ""));
            if (tradePrice < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "올바른 금액(0 이상의 숫자)을 입력해 주세요.", "입력 오류", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            tradeRepo.createTrade(loginMember.getMemberId(), productId, tradePrice);
            JOptionPane.showMessageDialog(
                    this, "거래가 완료되었습니다!\n'거래 및 매너평가' 탭에서 매너평가를 작성할 수 있습니다.");
            refreshCurrentTab();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1) {
                JOptionPane.showMessageDialog(this, "이미 거래가 완료된 상품입니다.", "거래 불가", JOptionPane.WARNING_MESSAGE);
            } else {
                showSqlError("거래 처리 중 오류가 발생했습니다.", ex);
            }
        }
    }

    private void handleSubmitReview() {
        Trade trade = tradeReviewPan.getSelectedTrade();
        if (trade == null) {
            JOptionPane.showMessageDialog(this, "평가할 거래를 위 목록에서 먼저 선택해 주세요.");
            return;
        }
        String content = tradeReviewPan.getReviewContent();
        if (content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "평가 내용을 입력해 주세요.");
            return;
        }

        String writerId = loginMember.getMemberId();
        String targetId = writerId.equals(trade.getBuyerId()) ? trade.getSellerId() : trade.getBuyerId();

        try {
            if (reviewRepo.existsByTradeAndWriter(trade.getTradeId(), writerId)) {
                JOptionPane.showMessageDialog(this, "이미 해당 거래에 대한 매너평가를 작성하셨습니다.");
                return;
            }
            MannerReview review = new MannerReview();
            review.setScore(tradeReviewPan.getReviewScore());
            review.setContent(content);
            review.setWriterId(writerId);
            review.setTargetId(targetId);
            review.setTradeId(trade.getTradeId());

            reviewRepo.insert(review);
            tradeReviewPan.clearReviewInput();
            refreshTradeReviewTab();
            refreshHeader();
            JOptionPane.showMessageDialog(this, "매너평가가 등록되었으며 상대방의 매너점수에 반영되었습니다.");
        } catch (SQLException ex) {
            showSqlError("매너평가 등록 중 오류가 발생했습니다.", ex);
        }
    }

    private void handleEditReview() {
        MannerReview review = tradeReviewPan.getSelectedWrittenReview();
        if (review == null) {
            JOptionPane.showMessageDialog(this, "수정할 매너평가를 '내가 작성한 매너평가' 탭에서 선택해 주세요.");
            return;
        }

        JComboBox<Integer> scoreBox = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1});
        scoreBox.setSelectedItem(review.getScore());
        JTextField tfContent = new JTextField(review.getContent(), 26);

        JPanel panel = new JPanel(new GridLayout(2, 2, 8, 8));
        panel.add(new JLabel("점수 (1~5):"));
        panel.add(scoreBox);
        panel.add(new JLabel("평가내용:"));
        panel.add(tfContent);

        int res = JOptionPane.showConfirmDialog(this, panel, "매너평가 수정", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }

        String newContent = tfContent.getText().trim();
        if (newContent.isEmpty()) {
            JOptionPane.showMessageDialog(this, "평가 내용을 입력해 주세요.");
            return;
        }

        try {
            reviewRepo.update(review.getReviewId(), loginMember.getMemberId(), review.getTargetId(),
                    (Integer) scoreBox.getSelectedItem(), newContent);
            refreshTradeReviewTab();
            refreshHeader();
            JOptionPane.showMessageDialog(this, "매너평가가 수정되었습니다.");
        } catch (SQLException ex) {
            showSqlError("매너평가 수정 중 오류가 발생했습니다.", ex);
        }
    }

    private void handleDeleteReview() {
        MannerReview review = tradeReviewPan.getSelectedWrittenReview();
        if (review == null) {
            JOptionPane.showMessageDialog(this, "삭제할 매너평가를 '내가 작성한 매너평가' 탭에서 선택해 주세요.");
            return;
        }
        int ans = JOptionPane.showConfirmDialog(
                this, "선택한 매너평가(#" + review.getReviewId() + ")를 삭제하시겠습니까?",
                "매너평가 삭제", JOptionPane.YES_NO_OPTION);
        if (ans != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            reviewRepo.delete(review.getReviewId(), loginMember.getMemberId(), review.getTargetId());
            refreshTradeReviewTab();
            refreshHeader();
            JOptionPane.showMessageDialog(this, "매너평가가 삭제되었습니다.");
        } catch (SQLException ex) {
            showSqlError("매너평가 삭제 중 오류가 발생했습니다.", ex);
        }
    }

    private void handleUpdateMember() {
        try {
            Member updated = memberCatPan.buildUpdatedMember();
            if (memberRepo.existsByNickname(updated.getNickname(), updated.getMemberId())) {
                JOptionPane.showMessageDialog(this, "이미 사용 중인 닉네임입니다.", "중복 확인", JOptionPane.WARNING_MESSAGE);
                return;
            }
            memberRepo.update(updated);
            refreshMemberCategoryTab();
            JOptionPane.showMessageDialog(this, "회원 정보가 수정되었습니다.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "입력 확인", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            showSqlError("회원 정보 수정 중 오류가 발생했습니다.", ex);
        }
    }

    private void handleDeleteMember() {
        int ans = JOptionPane.showConfirmDialog(
                this,
                "정말로 회원 탈퇴하시겠습니까?\n(등록 상품·채팅·거래·매너평가 이력이 있는 계정은 탈퇴가 제한됩니다.)",
                "회원 탈퇴", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ans != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            memberRepo.delete(loginMember.getMemberId());
            JOptionPane.showMessageDialog(this, "회원 탈퇴가 완료되었습니다.");
            dispose();
            new LoginController();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 2292) {
                JOptionPane.showMessageDialog(
                        this,
                        "등록한 상품, 채팅, 거래 또는 매너평가 이력이 남아 있어 탈퇴할 수 없습니다.",
                        "탈퇴 불가", JOptionPane.WARNING_MESSAGE);
            } else {
                showSqlError("회원 탈퇴 중 오류가 발생했습니다.", ex);
            }
        }
    }

    private void handleInsertCategory() {
        String name = memberCatPan.getCategoryNameInput();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "추가할 카테고리명을 입력해 주세요.");
            return;
        }
        try {
            categoryRepo.insert(name);
            memberCatPan.clearCategoryInput();
            refreshAllCategories();
            JOptionPane.showMessageDialog(this, "카테고리가 추가되었습니다.");
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1) {
                JOptionPane.showMessageDialog(this, "이미 존재하는 카테고리명입니다.", "중복 오류", JOptionPane.WARNING_MESSAGE);
            } else {
                showSqlError("카테고리 추가 중 오류가 발생했습니다.", ex);
            }
        }
    }

    private void handleUpdateCategory() {
        Category selected = memberCatPan.getSelectedCategory();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "수정할 카테고리를 목록에서 선택해 주세요.");
            return;
        }
        String name = memberCatPan.getCategoryNameInput();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "변경할 카테고리명을 입력해 주세요.");
            return;
        }
        try {
            categoryRepo.update(selected.getCategoryId(), name);
            memberCatPan.clearCategoryInput();
            refreshAllCategories();
            JOptionPane.showMessageDialog(this, "카테고리명이 수정되었습니다.");
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1) {
                JOptionPane.showMessageDialog(this, "이미 존재하는 카테고리명입니다.", "중복 오류", JOptionPane.WARNING_MESSAGE);
            } else {
                showSqlError("카테고리 수정 중 오류가 발생했습니다.", ex);
            }
        }
    }

    private void handleDeleteCategory() {
        Category selected = memberCatPan.getSelectedCategory();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "삭제할 카테고리를 목록에서 선택해 주세요.");
            return;
        }
        int ans = JOptionPane.showConfirmDialog(
                this, "[" + selected.getCategoryName() + "] 카테고리를 삭제하시겠습니까?",
                "카테고리 삭제", JOptionPane.YES_NO_OPTION);
        if (ans != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            categoryRepo.delete(selected.getCategoryId());
            memberCatPan.clearCategoryInput();
            refreshAllCategories();
            JOptionPane.showMessageDialog(this, "카테고리가 삭제되었습니다.");
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 2292) {
                JOptionPane.showMessageDialog(
                        this, "해당 카테고리에 등록된 상품이 있어 삭제할 수 없습니다.",
                        "삭제 불가", JOptionPane.WARNING_MESSAGE);
            } else {
                showSqlError("카테고리 삭제 중 오류가 발생했습니다.", ex);
            }
        }
    }

    private void showSqlError(String title, SQLException e) {
        JOptionPane.showMessageDialog(
                this, title + "\n사유: " + e.getMessage(),
                "DB 오류", JOptionPane.ERROR_MESSAGE);
    }
}
