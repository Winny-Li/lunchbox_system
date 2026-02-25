package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Font;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import javax.swing.*;

public class MainFrame extends JFrame {
	
	private final controller.OrderController orderController = new controller.OrderController();
	
	
	// ====== Card ======
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);

    // ✅ 畫面維持單例（避免狀態亂掉）
    private final OrderView orderView = new OrderView();
    private final OrderReportView reportView = new OrderReportView();

    // ====== CIS（企業識別）色系 ======
    private static final Color CIS_BG_DARK = new Color(32, 40, 54);     // 深灰藍（Sidebar）
    private static final Color CIS_BG_CARD = new Color(250, 251, 253);  // 卡片背景（淡灰白）
    private static final Color CIS_PRIMARY = new Color(88, 116, 148);   // 霧藍主色（高亮）
    private static final Color CIS_PRIMARY_HOVER = new Color(72, 100, 132); // hover 深一點
    private static final Color CIS_TEXT_LIGHT = new Color(235, 238, 242);
    private static final Color CIS_TEXT_MUTED = new Color(160, 170, 185);
    private static final Color CIS_BORDER = new Color(220, 224, 230);

    // ====== Header ======
    private final JLabel titleLabel = new JLabel("點餐系統");
    private final JLabel timeLabel = new JLabel("-");
    private final JLabel staffLabel = new JLabel("店員：Admin");
    private final JLabel todaySalesLabel = new JLabel("今日營收：$ 0");

    // ====== Sidebar buttons ======
    private JButton btnOrder;
    private JButton btnReport;
    private JButton btnExit;

    // Timer
    private final Timer clockTimer;

    public MainFrame() {
        super("便當店 POS 系統");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(245, 246, 250)); // 背景淡灰，卡片更凸顯

        // Nimbus 外觀（可留可刪）
        setNimbusLookAndFeel();

        add(buildSidebar(), BorderLayout.WEST);
        add(buildHeader(), BorderLayout.NORTH);

        // 內容卡片
        cardPanel.setBorder(new EmptyBorder(12, 12, 12, 12));
        cardPanel.setBackground(getContentPane().getBackground());

        cardPanel.add(wrapAsCard(orderView), "order");
        cardPanel.add(wrapAsCard(reportView), "report");
        add(cardPanel, BorderLayout.CENTER);

        setMinimumSize(new Dimension(1180, 720));
        pack();
        setLocationRelativeTo(null);

        // 啟動時鐘
        clockTimer = new Timer(1000, e -> refreshClock());
        clockTimer.start();
        refreshClock();

        // 預設頁
        switchPage("order");
        refreshTodaySales();
    }

    // ========= UI: Sidebar =========
    private JPanel buildSidebar() {

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBackground(CIS_BG_DARK);
        sidebar.setBorder(new EmptyBorder(18, 14, 18, 14));

        // 品牌區（Logo + 名稱）
        JPanel brandPanel = new JPanel(new BorderLayout());
        brandPanel.setOpaque(false);
        brandPanel.setBorder(new EmptyBorder(0, 0, 18, 0));

        JLabel brand = new JLabel("LunchBox POS");
        brand.setForeground(CIS_TEXT_LIGHT);
        brand.setFont(new Font("微軟正黑體", Font.BOLD, 18));

        JLabel subtitle = new JLabel("便當店點餐系統");
        subtitle.setForeground(CIS_TEXT_MUTED);
        subtitle.setFont(new Font("微軟正黑體", Font.PLAIN, 12));

        brandPanel.add(brand, BorderLayout.NORTH);
        brandPanel.add(subtitle, BorderLayout.SOUTH);

        sidebar.add(brandPanel, BorderLayout.NORTH);

        // 導覽區
        JPanel nav = new JPanel();
        nav.setOpaque(false);
        nav.setLayout(new GridLayout(10, 1, 0, 10));

        // A) Sidebar 圖示（用 emoji，免外部圖檔、最穩）
        btnOrder = createNavButton("🛒  點餐系統");
        btnReport = createNavButton("📄  訂單查詢");
        btnExit = createNavButton("🚪  離開系統");

        nav.add(btnOrder);
        nav.add(btnReport);

        sidebar.add(nav, BorderLayout.CENTER);

        // 底部離開
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(btnExit, BorderLayout.SOUTH);
        sidebar.add(bottom, BorderLayout.SOUTH);

        // 事件
        btnOrder.addActionListener(e -> switchPage("order"));
        btnReport.addActionListener(e -> switchPage("report"));
        btnExit.addActionListener(e -> System.exit(0));

        return sidebar;
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("微軟正黑體", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setPreferredSize(new Dimension(200, 46));
        btn.setBorder(new EmptyBorder(10, 14, 10, 14));

        // 預設（未選中）
        styleNavNormal(btn);

        return btn;
    }

    private void styleNavNormal(JButton btn) {
        btn.setBackground(new Color(42, 52, 68));
        btn.setForeground(CIS_TEXT_LIGHT);
    }

    private void styleNavActive(JButton btn) {
        btn.setBackground(CIS_PRIMARY);
        btn.setForeground(Color.WHITE);
    }

    private void setActiveNav(String page) {
        // 還原
        styleNavNormal(btnOrder);
        styleNavNormal(btnReport);

        if ("order".equals(page)) styleNavActive(btnOrder);
        if ("report".equals(page)) styleNavActive(btnReport);
    }

    // ========= UI: Header =========
    private JPanel buildHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(12, 16, 12, 16));
        header.setBackground(CIS_BG_CARD);

        // 左：頁面標題
        titleLabel.setFont(new Font("微軟正黑體", Font.BOLD, 22));
        header.add(titleLabel, BorderLayout.WEST);

        // 右：資訊列（B）
        JPanel info = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        info.setOpaque(false);

        timeLabel.setFont(new Font("微軟正黑體", Font.PLAIN, 12));
        staffLabel.setFont(new Font("微軟正黑體", Font.PLAIN, 12));
        todaySalesLabel.setFont(new Font("微軟正黑體", Font.BOLD, 12));
        todaySalesLabel.setForeground(new Color(220, 20, 60)); // 紅色提醒營收

        info.add(pill(timeLabel));
        info.add(pill(staffLabel));
        info.add(pill(todaySalesLabel));

        header.add(info, BorderLayout.EAST);

        return header;
    }

    private JComponent pill(JComponent comp) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(true);
        p.setBackground(new Color(242, 244, 248));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CIS_BORDER),
                new EmptyBorder(6, 10, 6, 10)
        ));
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    // ========= Card Wrapper (像商用卡片) =========
    private JPanel wrapAsCard(JComponent view) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CIS_BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 232, 238)),
                new EmptyBorder(10, 10, 10, 10)
        ));
        card.add(view, BorderLayout.CENTER);
        return card;
    }

    // ========= 切頁 =========
    private void switchPage(String name) {
        cardLayout.show(cardPanel, name);
        cardPanel.revalidate();
        cardPanel.repaint();

        if ("order".equals(name)) titleLabel.setText("點餐系統");
        if ("report".equals(name)) titleLabel.setText("訂單查詢");

        setActiveNav(name);
    }

    // ========= 時鐘更新 =========
    private void refreshClock() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        timeLabel.setText("時間：" + LocalDateTime.now().format(fmt));
    }

    // ✅ 你之後可從 DB 查出今日營收後呼叫這個更新
    public void setTodaySales(int total) {
        todaySalesLabel.setText("今日營收：$ " + total);
    }
    
    private void refreshTodaySales() {
        int total = orderController.getTodaySalesTotal();
        setTodaySales(total); // 你 MainFrame 已經有這個方法
    }

    // ========= Look and Feel =========
    private static void setNimbusLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {}
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
	
    
	
}
