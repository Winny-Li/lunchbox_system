package view;

import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.util.UUID;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import controller.OrderController;
import dao.product.impl.ProductDaoImpl;
import model.Order;
import model.OrderItem;
import model.Product;
import javax.swing.*;
import java.awt.*;



public class OrderView extends JPanel {
	
    private JList<Product> productList;
    private JTable cartTable;
    private JLabel totalLabel;
    private JSpinner qtySpinner;

    private DefaultTableModel tableModel;
    private OrderController controller = new OrderController();
    private Order currentOrder;

    public OrderView() {

        currentOrder = new Order(UUID.randomUUID().toString());

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // ================= 左側 商品清單 =================
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.setPreferredSize(new Dimension(250, 0));

        JLabel menuLabel = new JLabel("商品清單");
        menuLabel.setFont(new Font("微軟正黑體", Font.BOLD, 18));
        leftPanel.add(menuLabel, BorderLayout.NORTH);

        productList = new JList<>(
                new ProductDaoImpl().findAll().toArray(new Product[0])
        );
        productList.setFont(new Font("微軟正黑體", Font.PLAIN, 16));
        leftPanel.add(new JScrollPane(productList), BorderLayout.CENTER);

        add(leftPanel, BorderLayout.WEST);

        // ================= 中間 購物車 =================
        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));

        JLabel cartLabel = new JLabel("訂單明細");
        cartLabel.setFont(new Font("微軟正黑體", Font.BOLD, 18));
        centerPanel.add(cartLabel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"商品名稱", "數量", "單價", "小計"}, 0
        );
        cartTable = new JTable(tableModel);
        cartTable.setRowHeight(24);
        cartTable.setFont(new Font("微軟正黑體", Font.PLAIN, 14));

        centerPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
        
        
     // ================= 下方 操作區 =================
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));

        // ✅ 上排：用 FlowLayout（最穩，不會被裁）
        JPanel topActionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));

        JLabel qtyLabel = new JLabel("數量");
        qtyLabel.setFont(new Font("微軟正黑體", Font.PLAIN, 14));
        topActionPanel.add(qtyLabel);

        qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
        qtySpinner.setFont(new Font("微軟正黑體", Font.PLAIN, 14));
        topActionPanel.add(qtySpinner);

        JButton addBtn = new JButton("加入購物車");
        addBtn.setFont(new Font("微軟正黑體", Font.BOLD, 14));
        topActionPanel.add(addBtn);

        JButton deleteBtn = new JButton("刪除商品");
        deleteBtn.setFont(new Font("微軟正黑體", Font.BOLD, 14));
        topActionPanel.add(deleteBtn);

        // ⭐重點：totalLabel 給足夠寬度，保證顯示完整
        totalLabel = new JLabel("總金額：$ 0");
        totalLabel.setFont(new Font("微軟正黑體", Font.BOLD, 24));
        totalLabel.setForeground(Color.RED);
        totalLabel.setPreferredSize(new Dimension(350, 35));
        topActionPanel.add(totalLabel);

        // ✅ 下排：送出按鈕（不要 null layout，避免不見）
        JPanel submitPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
        JButton submitBtn = new JButton("送出訂單");
        submitBtn.setFont(new Font("微軟正黑體", Font.BOLD, 16));
        submitPanel.add(submitBtn);

        bottomPanel.add(topActionPanel, BorderLayout.CENTER);
        bottomPanel.add(submitPanel, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);

        // ================= 事件 =================
        addBtn.addActionListener(e -> addToCart());
        deleteBtn.addActionListener(e -> deleteSelectedRow());
        submitBtn.addActionListener(e -> submitOrder());
    }
 
     
    

    // ================= 加入購物車 =================
    private void addToCart() {

        Product p = productList.getSelectedValue();
        if (p == null) {
            JOptionPane.showMessageDialog(this, "請選擇商品");
            return;
        }

        int qty = (int) qtySpinner.getValue();
        int subtotal = qty * p.getPrice();

        tableModel.addRow(new Object[]{
                p.getName(), qty, p.getPrice(), subtotal
        });

        currentOrder.addItem(
                new OrderItem(p.getId(), qty, p.getPrice())
        );

        updateTotal();
    }

    // ================= 刪除商品 =================
    private void deleteSelectedRow() {

        int row = cartTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "請選擇要刪除的商品");
            return;
        }

        tableModel.removeRow(row);
        currentOrder.removeItem(row);

       
        updateTotal();
    }

    // ================= 更新總金額 =================
    private void updateTotal() {
    
    	totalLabel.setText("總金額：$ " + currentOrder.getTotalAmount());
      
    }

    // ================= 送出訂單 =================
    private void submitOrder() {

        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "購物車是空的");
            return;
        }

        controller.createOrder(currentOrder);

        JOptionPane.showMessageDialog(this, "訂單完成！");
        
        SwingUtilities.invokeLater(() -> {
            java.awt.Window w = SwingUtilities.getWindowAncestor(this);
            if (w instanceof view.MainFrame) {
                ((view.MainFrame) w)
                    .setTodaySales(new controller.OrderController().getTodaySalesTotal());
            }
        });

        tableModel.setRowCount(0);
        currentOrder = new Order(UUID.randomUUID().toString());
        totalLabel.setText("總金額：$ 0");
    }
    
    

	
}
