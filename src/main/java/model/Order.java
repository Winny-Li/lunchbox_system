package model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class Order {
	
	
	private String orderNo;
    
    private List<OrderItem> items = new ArrayList<>();
    private Timestamp createdAt;
    private int summaryTotal;
    private Long id;

    public Order(String orderNo) {
        this.orderNo = orderNo;
    }

    public void addItem(OrderItem item) {
        items.add(item);
        
    }
    
    public void removeItem(int index) {
        items.remove(index);
    }
    
    public int getTotalAmount() {
        int total = 0;
        for (OrderItem item : items) {
            total += item.getPrice() * item.getQty();
        }
        return total;
    }


    public String getOrderNo() { return orderNo; }
   
    public List<OrderItem> getItems() { return items; }
    
    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
    
    public int getSummaryTotal() {
        return summaryTotal;
    }

    public void setSummaryTotal(int summaryTotal) {
        this.summaryTotal = summaryTotal;
    }
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    

}
