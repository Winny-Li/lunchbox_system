package model;

public class OrderItem {
	
	private Long productId;
    private int qty;
    private int price;

    public OrderItem(Long productId, int qty, int price) {
        this.productId = productId;
        this.qty = qty;
        this.price = price;
    }

    public Long getProductId() { return productId; }
    public int getQty() { return qty; }
    public int getPrice() { return price; }

}
