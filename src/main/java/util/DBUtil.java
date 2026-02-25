package util;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBUtil {
	
	
	public static void main(String[] args) throws Exception {
		// TODO Auto-generated method stub
		
		System.out.println(DBUtil.getConnection());

	}
	
	private static final String URL =
	        "jdbc:mysql://127.0.0.1:3306/lunchbox_system";
	    private static final String USER = "root";
	    private static final String PASSWORD = "1234";

	    public static Connection getConnection() throws Exception {
	        return DriverManager.getConnection(URL, USER, PASSWORD);
	    }

}
