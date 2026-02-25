package dao.order.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;

import dao.order.OrderDao;
import model.Order;
import model.OrderItem;
import model.OrderItemDetail;
import util.DBUtil;
import java.sql.*;

public class OrderDaoImpl implements OrderDao {

	@Override
	public void save(Order order) {
		// TODO Auto-generated method stub
		
		  try (Connection conn = DBUtil.getConnection()) {
	            conn.setAutoCommit(false);

	            String sqlOrder =
	                "INSERT INTO orders(order_no,total_amount) VALUES(?,?)";
	            PreparedStatement psOrder =
	                conn.prepareStatement(sqlOrder, Statement.RETURN_GENERATED_KEYS);

	            psOrder.setString(1, order.getOrderNo());
	            psOrder.setInt(2, order.getTotalAmount());
	            psOrder.executeUpdate();

	            ResultSet rs = psOrder.getGeneratedKeys();
	            rs.next();
	            long orderId = rs.getLong(1);

	            String sqlItem =
	                "INSERT INTO order_item(order_id,product_id,qty,price) VALUES(?,?,?,?)";
	            PreparedStatement psItem = conn.prepareStatement(sqlItem);

	            for (OrderItem item : order.getItems()) {
	                psItem.setLong(1, orderId);
	                psItem.setLong(2, item.getProductId());
	                psItem.setInt(3, item.getQty());
	                psItem.setInt(4, item.getPrice());
	                psItem.addBatch();
	            }

	            psItem.executeBatch();
	            conn.commit();

	        } catch (Exception e) {
	            e.printStackTrace();
	        }
		
	}

	@Override
	public List<Order> findByDate(String date) {
		// TODO Auto-generated method stub
		
	    List<Order> list = new ArrayList<>();

	    String sql = 
	            "SELECT id, order_no, total_amount, created_at"+
	            "FROM orders"+
	            "WHERE DATE(created_at) = ?"+
	            "ORDER BY created_at";
	            
	    		

	    try (Connection conn = DBUtil.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql)) {

	        ps.setString(1, date);
	        ResultSet rs = ps.executeQuery();

	        while (rs.next()) {
	        	
	        	Order o = new Order(rs.getString("order_no"));
	        	o.setId(rs.getLong("id")); 
	            o.setSummaryTotal(rs.getInt("total_amount"));
	            o.setCreatedAt(rs.getTimestamp("created_at"));
	            list.add(o);
	        	
	        	
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	    return list;
	}
	
	

	@Override
	public List<OrderItemDetail> findItemsByOrderId(long orderId) {
		// TODO Auto-generated method stub
		List<model.OrderItemDetail> list = new ArrayList<>();

	    String sql = 
	        "SELECT p.name AS product_name, i.qty, i.price"+
	        "FROM order_item i"+
	        "JOIN product p ON p.id = i.product_id"+
	        "WHERE i.order_id = ?"+
	        "ORDER BY i.id";
	        
	    		

	    try (Connection conn = DBUtil.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql)) {

	        ps.setLong(1, orderId);
	        ResultSet rs = ps.executeQuery();

	        while (rs.next()) {
	            list.add(new model.OrderItemDetail(
	                rs.getString("product_name"),
	                rs.getInt("qty"),
	                rs.getInt("price")
	            ));
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return list;
	}

	@Override
	public int findTodaySalesTotal() {
		// TODO Auto-generated method stub
		
		String sql = 
	            "SELECT COALESCE(SUM(total_amount), 0) AS total"+
	            "FROM orders"+
	            "WHERE DATE(created_at) = CURDATE()";
	            
				

	        try (Connection conn = DBUtil.getConnection();
	             PreparedStatement ps = conn.prepareStatement(sql);
	             ResultSet rs = ps.executeQuery()) {

	            if (rs.next()) {
	                return rs.getInt("total");
	            }

	        } catch (Exception e) {
	            e.printStackTrace();
	        }

	        return 0;
	    }
	
	
}
