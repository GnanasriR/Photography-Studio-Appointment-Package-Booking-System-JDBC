package com.studio.util;
import java.sql.*;

public class DBUtil {
	private static String url = "jdbc:oracle:thin:@localhost:1521:xe";
	private static String uname = "studioTest";
	private static String pass = "test";
	public static Connection getDBConnection() throws ClassNotFoundException{
		
		Connection con = null;
		try {
		Class.forName("oracle.jdbc.driver.OracleDriver");
	
		 con = DriverManager.getConnection(url , uname , pass);
		
		}catch(SQLException e) {
		System.out.println(e);
		}
		
		return con;
	}
	
	
}
