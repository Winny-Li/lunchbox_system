package dao.order;

import java.util.List;

import model.Order;

public interface OrderDao {
	
	void save(Order order);
	List<Order> findByDate(String date);
	List<model.OrderItemDetail> findItemsByOrderId(long orderId);
	int findTodaySalesTotal();

}
