package view;

import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import controller.OrderController;
import model.Order;
import model.OrderItemDetail;
import util.ExcelUtil;

public class OrderReportView extends JPanel {
	
	private JTable table;
    private DefaultTableModel model;
    private JTextField dateField;

    private OrderController controller = new OrderController();
    private List<Order> currentOrders;

    public OrderReportView() {

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // ===== 上方查詢區 =====
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("日期 (yyyy-MM-dd)："));

        dateField = new JTextField(10);
        dateField.setText(LocalDate.now().toString());
        top.add(dateField);

        JButton searchBtn = new JButton("查詢");
        JButton exportBtn = new JButton("匯出 Excel");
        JButton detailBtn = new JButton("查看明細"); // 可按鈕也可雙擊

        top.add(searchBtn);
        top.add(detailBtn);
        top.add(exportBtn);

        add(top, BorderLayout.NORTH);

        // ===== 表格 =====
        model = new DefaultTableModel(new Object[]{"訂單編號", "金額", "時間"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 不允許編輯
            }
        };

        table = new JTable(model);
        table.setRowHeight(24);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ===== 事件 =====
        searchBtn.addActionListener(e -> search());
        exportBtn.addActionListener(e -> export());
        detailBtn.addActionListener(e -> showDetailDialog());

        // ✅ 雙擊顯示明細
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showDetailDialog();
                }
            }
        });

        // 預設先查一次今天
        search();
    }

    private void search() {
        model.setRowCount(0);
        currentOrders = controller.search(dateField.getText());

        for (Order o : currentOrders) {
           
            model.addRow(new Object[]{
                o.getOrderNo(),
                o.getSummaryTotal(),
                o.getCreatedAt()
            });
        }
    }

    // ===== 彈出訂單明細 =====
    private void showDetailDialog() {

        if (currentOrders == null || currentOrders.isEmpty()) {
            JOptionPane.showMessageDialog(this, "沒有訂單資料，請先查詢");
            return;
        }

        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "請先選擇一筆訂單");
            return;
        }

        Order selected = currentOrders.get(row);

        if (selected.getId() == null) {
            JOptionPane.showMessageDialog(this, "訂單缺少 id，請確認 DAO 的 SQL 有 SELECT id");
            return;
        }

        List<OrderItemDetail> items = controller.getOrderItems(selected.getId());

        DefaultTableModel dm = new DefaultTableModel(new Object[]{"品項", "數量", "單價", "小計"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        int total = 0;
        for (OrderItemDetail it : items) {
            int subtotal = it.getQty() * it.getPrice();
            dm.addRow(new Object[]{
                it.getProductName(),
                it.getQty(),
                it.getPrice(),
                subtotal
            });
            total += subtotal;
        }

        JTable detailTable = new JTable(dm);
        detailTable.setRowHeight(24);

        JDialog dialog = new JDialog(
            (JFrame) SwingUtilities.getWindowAncestor(this),
            "訂單明細 - " + selected.getOrderNo(),
            true
        );

        dialog.setLayout(new BorderLayout(10, 10));
        dialog.add(new JScrollPane(detailTable), BorderLayout.CENTER);

        JLabel totalLabel = new JLabel("總金額：$ " + total, SwingConstants.RIGHT);
        totalLabel.setFont(new Font("微軟正黑體", Font.BOLD, 18));
        totalLabel.setBorder(new EmptyBorder(10, 10, 10, 10));
        dialog.add(totalLabel, BorderLayout.SOUTH);

        dialog.setSize(520, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void export() {
        if (currentOrders == null || currentOrders.isEmpty()) {
            JOptionPane.showMessageDialog(this, "沒有資料");
            return;
        }

        try {
            String path = "sales_" + dateField.getText() + ".xlsx";
            ExcelUtil.exportDailyReport(currentOrders, path, dateField.getText());
            JOptionPane.showMessageDialog(this, "匯出完成：" + path);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "匯出失敗：" + e.getMessage());
        }
    }

    // ====== 兼容你可能用 summaryTotal 或 totalAmount 的兩種 Order ======
    // 你如果已確定只有 summaryTotal 或只有 getTotalAmount，可以把這段移掉簡化
    private boolean hasSummaryTotal(Order o) {
        try {
            o.getClass().getMethod("getSummaryTotal");
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private int getSummaryTotal(Order o) {
        try {
            return (int) o.getClass().getMethod("getSummaryTotal").invoke(o);
        } catch (Exception e) {
            return o.getTotalAmount();
        }
    }

	
	
	/*
	private JTable table;
    private DefaultTableModel model;
    private JTextField dateField;
    private OrderController controller = new OrderController();
    private List<Order> currentOrders;

    public OrderReportView() {

        
        setSize(700, 450);
        setLayout(new BorderLayout(10, 10));

        // 上方
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("日期 (yyyy-MM-dd)："));

        dateField = new JTextField(10);
        dateField.setText(LocalDate.now().toString());
        top.add(dateField);

        JButton searchBtn = new JButton("查詢");
        JButton exportBtn = new JButton("匯出 Excel");

        top.add(searchBtn);
        top.add(exportBtn);

        add(top, BorderLayout.NORTH);

        // 表格
        model = new DefaultTableModel(
            new Object[]{"訂單編號", "金額", "時間"}, 0
        );
        table = new JTable(model);
        table.setRowHeight(24);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // 事件
        searchBtn.addActionListener(e -> search());
        exportBtn.addActionListener(e -> export());
    }

    private void search() {
        model.setRowCount(0);
        currentOrders = controller.search(dateField.getText());

        for (Order o : currentOrders) {
            model.addRow(new Object[]{
                o.getOrderNo(),
                o.getSummaryTotal(),
                o.getCreatedAt()
            });
        }
    }

    private void export() {
        if (currentOrders == null || currentOrders.isEmpty()) {
            JOptionPane.showMessageDialog(this, "沒有資料");
            return;
        }

        try {
            String path = "sales_" + dateField.getText() + ".xlsx";
            ExcelUtil.exportDailyReport(
                currentOrders, path, dateField.getText()
            );
            JOptionPane.showMessageDialog(this, "匯出完成：" + path);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    */
}
