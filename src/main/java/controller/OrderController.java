package controller;

import java.util.List;

import dao.order.OrderDao;
import dao.order.impl.OrderDaoImpl;
import model.Order;
import model.OrderItemDetail;
import service.OrderService;

public class OrderController {
	
	private OrderService service = new OrderService();

    public void createOrder(Order order) {
        service.submit(order);
    }
    
    public List<Order> search(String date) {
        return service.findByDate(date);
    }
    
    public List<OrderItemDetail> getOrderItems(long orderId) {
        return service.findItemsByOrderId(orderId);
    }
    
    public int getTodaySalesTotal() {
        return service.todaySalesTotal();
    }

}
