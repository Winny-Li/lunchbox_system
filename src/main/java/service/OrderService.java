package service;

import dao.order.impl.OrderDaoImpl;
import model.Order;
import model.OrderItemDetail;

import java.util.List;

import dao.order.OrderDao;

public class OrderService {
	
	private OrderDao orderDao = new OrderDaoImpl();

    public void submit(Order order) {
        orderDao.save(order);
    }
    
    public List<Order> findByDate(String date) {
        return orderDao.findByDate(date);
    }
    
    public List<OrderItemDetail> findItemsByOrderId(long orderId) {
        return orderDao.findItemsByOrderId(orderId);
    }
    
    public int todaySalesTotal() {
        return orderDao.findTodaySalesTotal();
    }

}
