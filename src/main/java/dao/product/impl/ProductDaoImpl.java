package dao.product.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import dao.product.ProductDao;
import model.Product;
import util.DBUtil;

public class ProductDaoImpl implements ProductDao {

	@Override
	public List<Product> findAll() {
		// TODO Auto-generated method stub
		
		List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM product WHERE status=1";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Product(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getInt("price")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
	}
	
	

}
