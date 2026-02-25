package model;

public class OrderItemDetail {
	
	private String productName;
    private int qty;
    private int price;

    public OrderItemDetail(String productName, int qty, int price) {
        this.productName = productName;
        this.qty = qty;
        this.price = price;
    }

    public String getProductName() { return productName; }
    public int getQty() { return qty; }
    public int getPrice() { return price; }
    public int getSubtotal() { return qty * price; }

}
